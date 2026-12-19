package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.mixer.MechanicalMixerBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import dev.travelboy.createfirmamola.Machine;
import dev.travelboy.createfirmamola.ProcessingRules;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

/**
 * Mixer: Create turns the recipe's time (100 when the recipe gives none) and the rotation speed into the
 * mixing time. This changes the recipe's part, so a rule of x2 doubles the mixing at any speed.
 */
@Mixin(MechanicalMixerBlockEntity.class)
abstract class MixerTimeMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/processing/recipe/StandardProcessingRecipe;getProcessingDuration()I"))
    private int createfirmamola$time(StandardProcessingRecipe<?> recipe, Operation<Integer> original) {
        int ticks = original.call(recipe);
        if (ticks == 0)
            ticks = 100;
        MechanicalMixerBlockEntity self = (MechanicalMixerBlockEntity) (Object) this;
        List<ItemStack> inputs = new ArrayList<>();
        if (self.getLevel() != null) {
            BlockEntity below = self.getLevel().getBlockEntity(self.getBlockPos().below(2));
            if (below instanceof BasinBlockEntity basin) {
                IItemHandler items = basin.getInputInventory();
                for (int i = 0; i < items.getSlots(); i++)
                    inputs.add(items.getStackInSlot(i));
            }
        }
        return Math.max(1, ProcessingRules.time(Machine.BASIN, null, recipe, inputs, ticks));
    }
}
