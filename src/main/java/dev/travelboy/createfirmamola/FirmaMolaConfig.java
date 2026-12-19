package dev.travelboy.createfirmamola;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** config/createfirmamola-common.toml: every switch a modpack needs. */
public final class FirmaMolaConfig {
    public static final ModConfigSpec SPEC;

    private static final ModConfigSpec.BooleanValue ENABLED;
    private static final Map<Machine, ModConfigSpec.BooleanValue> MACHINES = new EnumMap<>(Machine.class);
    private static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_RECIPE_TYPES;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> DISABLED_RECIPES;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> TIME_RULES;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> TRAIT_RULES;

    private static volatile Set<ResourceLocation> disabledTypes = Set.of();
    private static volatile Set<ResourceLocation> disabledRecipes = Set.of();

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Create: Firma Mola. Food made by Create machines keeps the age (creation date) and traits",
            "of the TerraFirmaCraft food that went in, like TFC's own quern and crafting do.",
            "Item tags for modpacks:",
            "  #createfirmamola:fresh_output   outputs that always start fresh",
            "  #createfirmamola:no_age_source  inputs that never pass their age on",
            "  #createfirmamola:carries_age    non-food in-between items that carry the age to the next step",
            "Mods and KubeJS can also listen to dev.travelboy.createfirmamola.api.FoodAgeTransferEvent to change",
            "or cancel any single transfer.");
        ENABLED = b.comment("Master switch. false: every Create output starts fresh, as without this mod.")
            .define("enabled", true);

        b.comment("Turn single machines off. false: food made by that machine starts fresh.").push("machines");
        for (Machine m : Machine.values())
            MACHINES.put(m, b.comment(m.description()).define(m.key(), true));
        b.pop();

        b.comment("Turn single recipe types or recipes off.").push("recipes");
        DISABLED_RECIPE_TYPES = b.comment("Recipe types whose outputs always start fresh, for example \"create:haunting\"")
            .defineListAllowEmpty("disabled_recipe_types", List.of(), () -> "create:milling", FirmaMolaConfig::isId);
        DISABLED_RECIPES = b.comment("Recipe ids whose outputs always start fresh, for example \"terraforma:milling/wheat_food_flour\"")
            .defineListAllowEmpty("disabled_recipes", List.of(), () -> "minecraft:example", FirmaMolaConfig::isId);
        b.pop();

        b.comment("How long machines take. Works for the millstone, crushing wheels, saw, mixer (machine \"basin\")",
            "and encased fan. The press, deployer, spout and mechanical crafter run on a fixed cycle set by",
            "their rotation speed, so they have no time to change here.",
            "Each rule is \"<machine> <what> <time>\". Rules are checked top to bottom and the first one that fits",
            "is used, so put the most specific rules first.",
            "  machine: millstone, crushing_wheels, saw, basin, fan, or * for any. The fan can be narrowed to one",
            "           kind: fan:splashing, fan:haunting, fan:smoking, fan:blasting.",
            "  what:    an item id (tfc:food/wheat_grain), an item tag (#c:foods/grain), recipe:<recipe id>,",
            "           type:<recipe type> (type:create:milling), or * for anything. Items are the inputs; the",
            "           mixer fits when any item in the basin fits. The fan has no recipe yet, so only items fit.",
            "  time:    ticks (200 = 10 seconds), or a multiplier of Create's own time (x2 = twice as long, x0.5 = half).",
            "Examples: \"millstone #c:foods/grain x2\", \"fan:splashing tfc:food/rye_grain 300\", \"* * x1.5\"",
            "Mods and KubeJS can change any single time with dev.travelboy.createfirmamola.api.ProcessingTimeEvent.")
            .push("processing_time");
        TIME_RULES = b.defineListAllowEmpty("rules", List.of(), () -> "millstone * x1", o -> o instanceof String);
        b.pop();

        b.comment("Extra TerraFirmaCraft food traits for food that machines make from food, after it gets the",
            "input's age. Each rule is \"<machine> <what> <trait>\"; every rule that fits is used.",
            "  machine: any machine key from the [machines] list, or * for any (no fan:<kind> here; use type: below).",
            "  what:    the output item id, #item tag, recipe:<recipe id>, type:<recipe type>, or *.",
            "  trait:   a food trait id to add (tfc:wood_grilled), or with a minus in front to remove it (-tfc:salted).",
            "Examples: \"fan type:create:smoking tfc:wood_grilled\", \"basin * -tfc:brined\"")
            .push("traits");
        TRAIT_RULES = b.defineListAllowEmpty("rules", List.of(), () -> "millstone * tfc:salted", o -> o instanceof String);
        b.pop();

        SPEC = b.build();
    }

    private FirmaMolaConfig() {}

    private static boolean isId(Object o) {
        return o instanceof String s && ResourceLocation.tryParse(s) != null;
    }

    public static boolean enabled() {
        return SPEC.isLoaded() ? ENABLED.get() : true;
    }

    public static boolean machineEnabled(Machine m) {
        return SPEC.isLoaded() ? MACHINES.get(m).get() : true;
    }

    public static boolean recipeTypeDisabled(ResourceLocation type) {
        return type != null && disabledTypes.contains(type);
    }

    public static boolean recipeDisabled(ResourceLocation id) {
        return id != null && disabledRecipes.contains(id);
    }

    static void onConfigChanged(ModConfigEvent.Loading event) {
        refresh(event);
    }

    static void onConfigReloaded(ModConfigEvent.Reloading event) {
        refresh(event);
    }

    private static void refresh(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC)
            return;
        disabledTypes = parse(DISABLED_RECIPE_TYPES.get());
        disabledRecipes = parse(DISABLED_RECIPES.get());
        ProcessingRules.setTimeRules(TIME_RULES.get());
        ProcessingRules.setTraitRules(TRAIT_RULES.get());
    }

    private static Set<ResourceLocation> parse(List<? extends String> list) {
        return list.stream().map(ResourceLocation::tryParse).filter(r -> r != null).collect(Collectors.toUnmodifiableSet());
    }
}
