package dev.travelboy.createfirmamola.mixin;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import dev.travelboy.createfirmamola.Machine;
import dev.travelboy.createfirmamola.ProcessingRules;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * Encased fan: the time an item has to stay in the air stream, on a belt or depot and as a dropped item.
 * Create's own time is the fanProcessingTime config times a stack-size factor.
 */
@Mixin(FanProcessing.class)
abstract class FanTimeMixin {
    @ModifyVariable(method = "applyProcessing(Lcom/simibubi/create/content/kinetics/belt/transport/TransportedItemStack;Lnet/minecraft/world/level/Level;Lcom/simibubi/create/content/kinetics/fan/processing/FanProcessingType;)Lcom/simibubi/create/content/kinetics/belt/behaviour/TransportedItemStackHandlerBehaviour$TransportedResult;",
        at = @At("STORE"), ordinal = 1)
    private static int createfirmamola$beltTime(int time, TransportedItemStack transported, Level world, FanProcessingType type) {
        return ProcessingRules.time(Machine.FAN, variant(type), null, List.of(transported.stack), time);
    }

    @ModifyVariable(method = "decrementProcessingTime", at = @At("STORE"), ordinal = 1)
    private static int createfirmamola$entityTime(int time, ItemEntity entity, FanProcessingType type) {
        return ProcessingRules.time(Machine.FAN, variant(type), null, List.of(entity.getItem()), time);
    }

    private static String variant(FanProcessingType type) {
        ResourceLocation key = CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(type);
        return key == null ? null : key.toString();
    }
}
