package dev.travelboy.createfirmamola.mixin;

import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Crushing wheels process the whole input stack at once, so every output shares the stack's age. */
@Mixin(CrushingWheelControllerBlockEntity.class)
abstract class CrushingWheelControllerBlockEntityMixin {
    @Inject(method = "applyRecipe", at = @At("HEAD"))
    private void createfirmamola$open(CallbackInfo ci) {
        Freshness.push(Machine.CRUSHING_WHEELS, true,
            ((CrushingWheelControllerBlockEntity) (Object) this).inventory.getStackInSlot(0));
    }

    @Inject(method = "applyRecipe", at = @At("RETURN"))
    private void createfirmamola$close(CallbackInfo ci) {
        Freshness.pop();
    }
}
