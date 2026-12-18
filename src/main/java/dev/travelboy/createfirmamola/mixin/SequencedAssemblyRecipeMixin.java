package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/**
 * Each step of a sequenced assembly. Inside a machine hook the machine's own frame (which also knows a
 * deployer's held item) handles the step; this covers machines from other mods that run sequenced steps.
 */
@Mixin(SequencedAssemblyRecipe.class)
abstract class SequencedAssemblyRecipeMixin {
    @ModifyReturnValue(method = "advance", at = @At("RETURN"))
    private ItemStack createfirmamola$carryAge(ItemStack result, ResourceLocation id, ItemStack input, RandomSource random) {
        if (Freshness.current() != null)
            return result;
        return Freshness.apply(Machine.SEQUENCED_ASSEMBLY, (SequencedAssemblyRecipe) (Object) this, id, List.of(input), result);
    }
}
