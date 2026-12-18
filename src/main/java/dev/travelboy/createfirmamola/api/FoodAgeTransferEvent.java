package dev.travelboy.createfirmamola.api;

import dev.travelboy.createfirmamola.Machine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Posted on NeoForge.EVENT_BUS each time a Create machine is about to give an output the age of its food
 * inputs. Cancel it to let this output start fresh. Change the sources (the food stacks whose age is used;
 * the oldest wins when there are several) or replace the output to change the result.
 * <p>
 * KubeJS: {@code NativeEvents.onEvent('dev.travelboy.createfirmamola.api.FoodAgeTransferEvent', e => { ... })}
 */
public class FoodAgeTransferEvent extends Event implements ICancellableEvent {
    private final Machine machine;
    @Nullable
    private final Recipe<?> recipe;
    @Nullable
    private final ResourceLocation recipeId;
    private final List<ItemStack> sources;
    private ItemStack output;

    public FoodAgeTransferEvent(Machine machine, @Nullable Recipe<?> recipe, @Nullable ResourceLocation recipeId,
                                List<ItemStack> sources, ItemStack output) {
        this.machine = machine;
        this.recipe = recipe;
        this.recipeId = recipeId;
        this.sources = sources;
        this.output = output;
    }

    /** The machine doing the processing. */
    public Machine getMachine() {
        return machine;
    }

    /** The recipe, when known. */
    @Nullable
    public Recipe<?> getRecipe() {
        return recipe;
    }

    /** The recipe id, when known (recipes inside a sequenced assembly have none). */
    @Nullable
    public ResourceLocation getRecipeId() {
        return recipeId;
    }

    /** The food inputs whose age is used (one item each). Mutable. */
    public List<ItemStack> getSources() {
        return sources;
    }

    /** The output that will get the age. A copy: changing it is safe. */
    public ItemStack getOutput() {
        return output;
    }

    public void setOutput(ItemStack output) {
        this.output = output;
    }
}
