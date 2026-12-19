package dev.travelboy.createfirmamola;

import com.mojang.logging.LogUtils;
import dev.travelboy.createfirmamola.api.ProcessingTimeEvent;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.FoodTrait;
import net.dries007.tfc.common.component.food.FoodTraits;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The config's rule lists: how long a machine takes (processing_time.rules) and which TFC food traits it adds
 * or removes (traits.rules). Every rule reads "machine what value". For times the first rule that fits wins;
 * every trait rule that fits is used.
 */
public final class ProcessingRules {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static volatile List<TimeRule> timeRules = List.of();
    private static volatile List<TraitRule> traitRules = List.of();

    private ProcessingRules() {}

    // ---- what a rule matches --------------------------------------------------------------------------------

    /** "millstone", "fan", "fan:splashing" or "*". */
    record MachineFilter(@Nullable String key, @Nullable String variant) {
        static MachineFilter parse(String s) {
            if (s.equals("*"))
                return new MachineFilter(null, null);
            int colon = s.indexOf(':');
            String key = colon < 0 ? s : s.substring(0, colon);
            String variant = colon < 0 ? null : s.substring(colon + 1);
            boolean known = false;
            for (Machine m : Machine.values())
                known |= m.key().equals(key);
            if (!known)
                throw new IllegalArgumentException("unknown machine \"" + key + "\"");
            return new MachineFilter(key, variant);
        }

        boolean matches(Machine machine, @Nullable String variant) {
            if (key == null)
                return true;
            if (!key.equals(machine.key()))
                return false;
            if (this.variant == null)
                return true;
            if (variant == null)
                return false;
            // "splashing" matches "create:splashing"; a full id must be equal.
            return this.variant.contains(":") ? this.variant.equals(variant) : variant.endsWith(":" + this.variant) || variant.equals(this.variant);
        }
    }

    /** An item id, #tag, recipe:id, type:id or "*". */
    record Target(Kind kind, @Nullable ResourceLocation id, @Nullable TagKey<Item> tag) {
        enum Kind { ANY, ITEM, TAG, RECIPE, TYPE }

        static Target parse(String s) {
            if (s.equals("*"))
                return new Target(Kind.ANY, null, null);
            if (s.startsWith("#"))
                return new Target(Kind.TAG, null, TagKey.create(Registries.ITEM, parseId(s.substring(1))));
            if (s.startsWith("recipe:"))
                return new Target(Kind.RECIPE, parseId(s.substring(7)), null);
            if (s.startsWith("type:"))
                return new Target(Kind.TYPE, parseId(s.substring(5)), null);
            return new Target(Kind.ITEM, parseId(s), null);
        }

        boolean matches(@Nullable ResourceLocation recipeId, @Nullable ResourceLocation typeId, List<ItemStack> items) {
            return switch (kind) {
                case ANY -> true;
                case RECIPE -> id.equals(recipeId);
                case TYPE -> id.equals(typeId);
                case ITEM -> items.stream().anyMatch(s -> !s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).equals(id));
                case TAG -> items.stream().anyMatch(s -> !s.isEmpty() && s.is(tag));
            };
        }
    }

    record TimeRule(String text, MachineFilter machine, Target target, boolean multiply, double value) {
        int apply(int ticks) {
            if (!multiply)
                return (int) value;
            return (int) Math.round(ticks * value);
        }
    }

    record TraitRule(String text, MachineFilter machine, Target target, boolean remove, ResourceLocation trait) {}

    // ---- parsing ---------------------------------------------------------------------------------------------

    private static ResourceLocation parseId(String s) {
        ResourceLocation id = ResourceLocation.tryParse(s);
        if (id == null)
            throw new IllegalArgumentException("not a valid id: \"" + s + "\"");
        return id;
    }

    private static String[] split(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 3)
            throw new IllegalArgumentException("needs three parts: machine, what, value");
        return parts;
    }

    static void setTimeRules(List<? extends String> lines) {
        List<TimeRule> rules = new ArrayList<>();
        for (String line : lines) {
            try {
                String[] p = split(line);
                String v = p[2].toLowerCase(Locale.ROOT);
                boolean multiply = v.startsWith("x") || v.startsWith("*");
                double value = Double.parseDouble(multiply ? v.substring(1) : v);
                if (value < 0 || (!multiply && value != Math.floor(value)))
                    throw new IllegalArgumentException("time must be whole ticks (200) or a multiplier (x1.5)");
                rules.add(new TimeRule(line, MachineFilter.parse(p[0]), Target.parse(p[1]), multiply, value));
            } catch (RuntimeException e) {
                LOGGER.warn("Create: Firma Mola: skipping processing_time rule \"{}\": {}", line, e.getMessage());
            }
        }
        timeRules = List.copyOf(rules);
    }

    static void setTraitRules(List<? extends String> lines) {
        List<TraitRule> rules = new ArrayList<>();
        for (String line : lines) {
            try {
                String[] p = split(line);
                boolean remove = p[2].startsWith("-");
                rules.add(new TraitRule(line, MachineFilter.parse(p[0]), Target.parse(p[1]), remove,
                    parseId(remove ? p[2].substring(1) : p[2])));
            } catch (RuntimeException e) {
                LOGGER.warn("Create: Firma Mola: skipping traits rule \"{}\": {}", line, e.getMessage());
            }
        }
        traitRules = List.copyOf(rules);
    }

    /** For tests and mods: replace both rule lists at once (the config does this when it loads). */
    public static void setRules(List<String> time, List<String> traits) {
        setTimeRules(time);
        setTraitRules(traits);
    }

    // ---- processing time -------------------------------------------------------------------------------------

    /**
     * The time a machine takes for these inputs: the first fitting processing_time rule, then the
     * ProcessingTimeEvent. Returns the ticks unchanged when nothing applies.
     */
    public static int time(Machine machine, @Nullable String variant, @Nullable Recipe<?> recipe,
                           List<ItemStack> inputs, int ticks) {
        ResourceLocation recipeId = recipe == null ? null : RecipeIds.of(recipe);
        ResourceLocation typeId = recipe == null ? null : BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
        int result = ticks;
        for (TimeRule rule : timeRules) {
            if (rule.machine.matches(machine, variant) && rule.target.matches(recipeId, typeId, inputs)) {
                result = rule.apply(ticks);
                break;
            }
        }
        List<ItemStack> copies = new ArrayList<>(inputs.size());
        for (ItemStack s : inputs)
            if (!s.isEmpty())
                copies.add(s.copy());
        ProcessingTimeEvent event = new ProcessingTimeEvent(machine, variant, recipe, recipeId, copies, ticks, Math.max(0, result));
        NeoForge.EVENT_BUS.post(event);
        return event.getTicks();
    }

    // ---- traits ----------------------------------------------------------------------------------------------

    /** Adds and removes the traits the traits.rules give this food output. Returns the (maybe new) stack. */
    public static ItemStack traits(Machine machine, @Nullable Recipe<?> recipe, @Nullable ResourceLocation recipeId,
                                   ItemStack output) {
        List<TraitRule> rules = traitRules;
        if (rules.isEmpty() || output.get(TFCComponents.FOOD) == null)
            return output;
        ResourceLocation typeId = recipe == null ? null : BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
        List<ItemStack> self = List.of(output);
        for (TraitRule rule : rules) {
            if (!rule.machine.matches(machine, null) || !rule.target.matches(recipeId, typeId, self))
                continue;
            Optional<Holder.Reference<FoodTrait>> trait = FoodTraits.REGISTRY.getHolder(rule.trait);
            if (trait.isEmpty()) {
                LOGGER.warn("Create: Firma Mola: traits rule \"{}\": no food trait {}", rule.text, rule.trait);
                continue;
            }
            if (rule.remove)
                output = FoodCapability.removeTrait(output, trait.get());
            else if (!FoodCapability.hasTrait(output, trait.get()))
                output = FoodCapability.applyTrait(output, trait.get());
        }
        return output;
    }
}
