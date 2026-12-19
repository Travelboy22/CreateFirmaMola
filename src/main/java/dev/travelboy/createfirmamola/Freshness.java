package dev.travelboy.createfirmamola;

import com.simibubi.create.AllDataComponents;
import dev.travelboy.createfirmamola.api.FoodAgeTransferEvent;
import net.dries007.tfc.common.component.TFCComponents;
import net.dries007.tfc.common.component.food.FoodCapability;
import net.dries007.tfc.common.component.food.FoodComponent;
import net.dries007.tfc.common.component.food.IFood;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Gives Create outputs the age of their TFC food inputs.
 * <p>
 * Each machine hook pushes a frame with the inputs it is about to use up, and pops it when done. Outputs made
 * while the frame is open (by Create's ProcessingRecipe.rollResults, or handed over by the hook itself) get
 * the oldest input's creation date and traits through TFC's own FoodCapability.updateFoodFromPrevious /
 * updateFoodFromAllPrevious, the same code TFC's copy_food and copy_oldest_food modifiers run.
 */
public final class Freshness {
    private static final ThreadLocal<Deque<Frame>> FRAMES = ThreadLocal.withInitial(ArrayDeque::new);

    private Freshness() {}

    public static final class Frame {
        final Machine machine;
        final List<ItemStack> sources;
        /** true: outputs are handled as Create's rollResults makes them. false: the hook hands them over itself. */
        final boolean atRoll;
        /** Outputs already given an age, so none gets its traits twice. */
        final Set<ItemStack> handled = Collections.newSetFromMap(new IdentityHashMap<>());

        Frame(Machine machine, List<ItemStack> sources, boolean atRoll) {
            this.machine = machine;
            this.sources = sources;
            this.atRoll = atRoll;
        }

        public Machine machine() {
            return machine;
        }
    }

    // ---- frames ------------------------------------------------------------------------------------------

    public static void push(Machine machine, boolean atRoll, Collection<ItemStack> sources) {
        List<ItemStack> copies = new ArrayList<>();
        for (ItemStack s : sources)
            if (s != null && !s.isEmpty())
                copies.add(s.copyWithCount(1));
        FRAMES.get().push(new Frame(machine, copies, atRoll));
    }

    public static void push(Machine machine, boolean atRoll, ItemStack... sources) {
        push(machine, atRoll, java.util.Arrays.asList(sources));
    }

    /** A frame that inherits the machine and extra sources (a deployer's held item) of the frame around it. */
    public static void pushInheriting(Machine fallback, boolean atRoll, ItemStack source) {
        Frame outer = current();
        List<ItemStack> sources = new ArrayList<>();
        sources.add(source);
        if (outer != null)
            sources.addAll(outer.sources);
        push(outer != null ? outer.machine : fallback, atRoll, sources);
    }

    public static void pop() {
        FRAMES.get().poll();
    }

    @Nullable
    public static Frame current() {
        return FRAMES.get().peek();
    }

    static void clearFrames() {
        FRAMES.get().clear();
    }

    // ---- hooks -------------------------------------------------------------------------------------------

    /** Create's ProcessingRecipe.rollResults just made these outputs. */
    public static List<ItemStack> onRolled(Recipe<?> recipe, List<ItemStack> outputs) {
        Frame f = current();
        if (f == null || !f.atRoll)
            return outputs;
        return applyAll(f, recipe, outputs);
    }

    /** Gives every output in the list the frame's age. Returns a new list; the stacks in it are new where changed. */
    public static List<ItemStack> applyAll(Frame f, @Nullable Recipe<?> recipe, List<ItemStack> outputs) {
        List<ItemStack> result = new ArrayList<>(outputs.size());
        for (ItemStack out : outputs)
            result.add(applyOne(f, recipe, out));
        return result;
    }

    public static ItemStack applyOne(Frame f, @Nullable Recipe<?> recipe, ItemStack out) {
        if (f.handled.contains(out))
            return out;
        ItemStack aged = apply(f.machine, recipe, null, f.sources, out);
        f.handled.add(aged);
        return aged;
    }

    /** Marks an output as done in the current frame, so later hooks leave it alone. */
    public static void markHandled(ItemStack stack) {
        Frame f = current();
        if (f != null)
            f.handled.add(stack);
    }

    // ---- the transfer ------------------------------------------------------------------------------------

    /**
     * Returns the output with the age of the food among the sources, or the output itself when nothing
     * applies. Never changes the stack it is given (it may be a recipe's template).
     */
    public static ItemStack apply(Machine machine, @Nullable Recipe<?> recipe, @Nullable ResourceLocation recipeId,
                                  List<ItemStack> sources, ItemStack output) {
        if (output.isEmpty() || sources.isEmpty() || !FirmaMolaConfig.enabled())
            return output;
        if (output.is(CreateFirmaMola.FRESH_OUTPUT))
            return output;

        boolean outputIsFood = output.get(TFCComponents.FOOD) != null;
        boolean outputCarries = !outputIsFood
            && (output.has(AllDataComponents.SEQUENCED_ASSEMBLY) || output.is(CreateFirmaMola.CARRIES_AGE));
        if (!outputIsFood && !outputCarries)
            return output;

        List<ItemStack> food = new ArrayList<>();
        boolean viaAssembly = outputCarries && output.has(AllDataComponents.SEQUENCED_ASSEMBLY);
        for (ItemStack s : sources) {
            if (s.isEmpty() || s.is(CreateFirmaMola.NO_AGE_SOURCE))
                continue;
            CarriedFood carried = s.get(CreateFirmaMola.CARRIED_FOOD.get());
            if (carried != null) {
                food.addAll(carried.sources());
                viaAssembly |= s.has(AllDataComponents.SEQUENCED_ASSEMBLY);
            }
            FoodComponent fc = s.get(TFCComponents.FOOD);
            // Dates below zero are TFC's flags. Only "rotten" passes on; "never decays" belongs to display
            // and creative copies, not to food that is really aging.
            if (fc != null && (fc.getCreationDate() >= 0 || fc.getCreationDate() == IFood.ROTTEN_FLAG))
                food.add(s.copyWithCount(1));
        }
        if (food.isEmpty())
            return output;

        Machine checked = viaAssembly && machine != Machine.SEQUENCED_ASSEMBLY ? Machine.SEQUENCED_ASSEMBLY : machine;
        if (!FirmaMolaConfig.machineEnabled(machine) || !FirmaMolaConfig.machineEnabled(checked))
            return output;
        if (recipe != null) {
            ResourceLocation type = BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType());
            if (FirmaMolaConfig.recipeTypeDisabled(type))
                return output;
            if (recipeId == null)
                recipeId = RecipeIds.of(recipe);
        }
        if (FirmaMolaConfig.recipeDisabled(recipeId))
            return output;

        FoodAgeTransferEvent event = new FoodAgeTransferEvent(machine, recipe, recipeId, food, output.copy());
        if (NeoForge.EVENT_BUS.post(event).isCanceled())
            return output;
        ItemStack result = event.getOutput();
        List<ItemStack> from = event.getSources();
        if (result.isEmpty() || from.isEmpty())
            return result;

        if (result.get(TFCComponents.FOOD) != null) {
            boolean rotten = from.stream().anyMatch(s -> {
                FoodComponent fc = s.get(TFCComponents.FOOD);
                return fc != null && fc.getCreationDate() == IFood.ROTTEN_FLAG;
            });
            if (rotten)
                return FoodCapability.setRotten(result);
            List<ItemStack> dated = from.stream().filter(s -> s.get(TFCComponents.FOOD) != null).toList();
            if (dated.size() == 1)
                result = FoodCapability.updateFoodFromPrevious(dated.get(0), result);
            else if (dated.size() > 1)
                result = FoodCapability.updateFoodFromAllPrevious(dated, result);
            return ProcessingRules.traits(machine, recipe, recipeId, result);
        }
        result.set(CreateFirmaMola.CARRIED_FOOD.get(), CarriedFood.of(oldestFirst(from)));
        return result;
    }

    /** At most a few stacks: the oldest one of each item. Keeps in-between items small. */
    private static List<ItemStack> oldestFirst(List<ItemStack> food) {
        List<ItemStack> kept = new ArrayList<>();
        outer:
        for (ItemStack s : food) {
            for (int i = 0; i < kept.size(); i++) {
                ItemStack k = kept.get(i);
                if (k.getItem() == s.getItem()) {
                    if (date(s) < date(k))
                        kept.set(i, s);
                    continue outer;
                }
            }
            kept.add(s);
        }
        return kept;
    }

    private static long date(ItemStack s) {
        FoodComponent fc = s.get(TFCComponents.FOOD);
        return fc == null ? Long.MAX_VALUE : fc.getCreationDate();
    }
}
