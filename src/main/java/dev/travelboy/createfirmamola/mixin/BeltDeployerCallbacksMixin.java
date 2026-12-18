package dev.travelboy.createfirmamola.mixin;

import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.deployer.BeltDeployerCallbacks;
import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A deployer working on a belt or depot: the item in its hand counts as an input too. */
@Mixin(BeltDeployerCallbacks.class)
abstract class BeltDeployerCallbacksMixin {
    @Inject(method = "activate", at = @At("HEAD"))
    private static void createfirmamola$open(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler,
                                             DeployerBlockEntity blockEntity, Recipe<?> recipe, CallbackInfo ci) {
        Freshness.push(Machine.DEPLOYER, false, blockEntity.getPlayer().getMainHandItem());
    }

    @Inject(method = "activate", at = @At("RETURN"))
    private static void createfirmamola$close(TransportedItemStack transported, TransportedItemStackHandlerBehaviour handler,
                                              DeployerBlockEntity blockEntity, Recipe<?> recipe, CallbackInfo ci) {
        Freshness.pop();
    }
}
