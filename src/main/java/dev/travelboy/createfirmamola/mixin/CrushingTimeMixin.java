package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import dev.travelboy.createfirmamola.Machine;
import dev.travelboy.createfirmamola.ProcessingRules;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Crushing wheels: the time an inserted stack takes. */
@Mixin(CrushingWheelControllerBlockEntity.class)
abstract class CrushingTimeMixin {
    @WrapOperation(method = "itemInserted", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/processing/recipe/StandardProcessingRecipe;getProcessingDuration()I"))
    private int createfirmamola$time(StandardProcessingRecipe<?> recipe, Operation<Integer> original,
                                     @Local(argsOnly = true) ItemStack stack) {
        return ProcessingRules.time(Machine.CRUSHING_WHEELS, null, recipe, List.of(stack), original.call(recipe));
    }
}
