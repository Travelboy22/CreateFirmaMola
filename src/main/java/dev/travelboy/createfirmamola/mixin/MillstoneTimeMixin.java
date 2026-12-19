package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import dev.travelboy.createfirmamola.Machine;
import dev.travelboy.createfirmamola.ProcessingRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Millstone: the time it grinds one input. */
@Mixin(MillstoneBlockEntity.class)
abstract class MillstoneTimeMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/millstone/MillingRecipe;getProcessingDuration()I"), require = 2)
    private int createfirmamola$time(MillingRecipe recipe, Operation<Integer> original) {
        int ticks = original.call(recipe);
        MillstoneBlockEntity self = (MillstoneBlockEntity) (Object) this;
        return ProcessingRules.time(Machine.MILLSTONE, null, recipe, List.of(self.inputInv.getStackInSlot(0)), ticks);
    }
}
