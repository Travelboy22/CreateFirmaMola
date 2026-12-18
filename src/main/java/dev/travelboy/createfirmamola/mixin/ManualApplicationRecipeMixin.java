package dev.travelboy.createfirmamola.mixin;

import com.simibubi.create.content.kinetics.deployer.ManualApplicationRecipe;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Item application by hand (or by a deployer facing a block): the held item is the input. */
@Mixin(ManualApplicationRecipe.class)
abstract class ManualApplicationRecipeMixin {
    @Inject(method = "manualApplicationRecipesApplyInWorld", at = @At("HEAD"))
    private static void createfirmamola$open(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        Freshness.push(Machine.HAND_APPLICATION, true, event.getItemStack());
    }

    @Inject(method = "manualApplicationRecipesApplyInWorld", at = @At("RETURN"))
    private static void createfirmamola$close(PlayerInteractEvent.RightClickBlock event, CallbackInfo ci) {
        Freshness.pop();
    }
}
