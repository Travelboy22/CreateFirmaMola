package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import dev.travelboy.createfirmamola.Machine;
import dev.travelboy.createfirmamola.ProcessingRules;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/**
 * Saw: the time per recipe, before Create scales it by stack size. Covers cutting recipes (their own time)
 * and stonecutting and woodcutting (Create's fixed 50 ticks).
 */
@Mixin(SawBlockEntity.class)
abstract class SawTimeMixin {
    @ModifyVariable(method = "start", at = @At("LOAD"), ordinal = 0)
    private int createfirmamola$time(int time, @Local(argsOnly = true) ItemStack inserted, @Local Recipe<?> recipe) {
        return ProcessingRules.time(Machine.SAW, null, recipe, List.of(inserted), time);
    }
}
