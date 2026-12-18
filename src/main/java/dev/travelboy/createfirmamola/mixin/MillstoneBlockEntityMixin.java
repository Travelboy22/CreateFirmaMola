package dev.travelboy.createfirmamola.mixin;

import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The millstone uses up one input per process() call. */
@Mixin(MillstoneBlockEntity.class)
abstract class MillstoneBlockEntityMixin {
    @Inject(method = "process", at = @At("HEAD"))
    private void createfirmamola$open(CallbackInfo ci) {
        Freshness.push(Machine.MILLSTONE, true, ((MillstoneBlockEntity) (Object) this).inputInv.getStackInSlot(0));
    }

    @Inject(method = "process", at = @At("RETURN"))
    private void createfirmamola$close(CallbackInfo ci) {
        Freshness.pop();
    }
}
