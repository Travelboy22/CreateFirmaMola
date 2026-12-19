package dev.travelboy.createfirmamola.api;

import dev.travelboy.createfirmamola.Machine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Posted on NeoForge.EVENT_BUS each time one of these machines starts working on an item and works out how
 * long it takes: millstone, crushing wheels, saw, mixer (machine BASIN) and encased fan. Set the ticks to
 * change the time. The config's processing_time rules have already been applied to getTicks().
 * <p>
 * KubeJS: {@code NativeEvents.onEvent('dev.travelboy.createfirmamola.api.ProcessingTimeEvent', e => { ... })}
 */
public class ProcessingTimeEvent extends Event {
    private final Machine machine;
    @Nullable
    private final String variant;
    @Nullable
    private final Recipe<?> recipe;
    @Nullable
    private final ResourceLocation recipeId;
    private final List<ItemStack> inputs;
    private final int defaultTicks;
    private int ticks;

    public ProcessingTimeEvent(Machine machine, @Nullable String variant, @Nullable Recipe<?> recipe,
                               @Nullable ResourceLocation recipeId, List<ItemStack> inputs, int defaultTicks, int ticks) {
        this.machine = machine;
        this.variant = variant;
        this.recipe = recipe;
        this.recipeId = recipeId;
        this.inputs = inputs;
        this.defaultTicks = defaultTicks;
        this.ticks = ticks;
    }

    /** The machine doing the processing. */
    public Machine getMachine() {
        return machine;
    }

    /** For the fan, the processing type ("create:splashing", "create:haunting", ...). Otherwise null. */
    @Nullable
    public String getVariant() {
        return variant;
    }

    /** The recipe, when known. The fan picks its recipe only when the time is up, so it has none here. */
    @Nullable
    public Recipe<?> getRecipe() {
        return recipe;
    }

    /** The recipe id, when known. */
    @Nullable
    public ResourceLocation getRecipeId() {
        return recipeId;
    }

    /** The items being processed (copies). The mixer lists every stack in the basin. */
    public List<ItemStack> getInputs() {
        return inputs;
    }

    /** The time Create would use without this mod, in ticks. */
    public int getDefaultTicks() {
        return defaultTicks;
    }

    /** The time that will be used, in ticks (20 ticks = 1 second). */
    public int getTicks() {
        return ticks;
    }

    public void setTicks(int ticks) {
        this.ticks = Math.max(0, ticks);
    }
}
