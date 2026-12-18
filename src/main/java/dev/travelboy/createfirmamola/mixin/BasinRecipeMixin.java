package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

/**
 * Basin (mixing, compacting, shapeless crafting). Create works out the outputs in a simulated pass, while the
 * basin still holds the ingredients it is about to take; that is when the outputs get their age. The real
 * pass reuses the same output list.
 */
@Mixin(BasinRecipe.class)
abstract class BasinRecipeMixin {
    @WrapOperation(method = "apply(Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;Lnet/minecraft/world/item/crafting/Recipe;Z)Z",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/processing/basin/BasinBlockEntity;acceptOutputs(Ljava/util/List;Ljava/util/List;Z)Z"))
    private static boolean createfirmamola$ageOutputs(BasinBlockEntity basin, List<ItemStack> outputs, List<FluidStack> fluids,
                                                      boolean simulate, Operation<Boolean> original,
                                                      @Local(argsOnly = true) Recipe<?> recipe,
                                                      @Local IItemHandler items, @Local(ordinal = 0) int[] extractedFromSlot) {
        if (simulate && !outputs.isEmpty()) {
            List<ItemStack> used = new ArrayList<>();
            for (int slot = 0; slot < extractedFromSlot.length && slot < items.getSlots(); slot++)
                if (extractedFromSlot[slot] > 0)
                    used.add(items.getStackInSlot(slot));
            Freshness.push(Machine.BASIN, false, used);
            try {
                Freshness.Frame frame = Freshness.current();
                for (int i = 0; i < outputs.size(); i++)
                    outputs.set(i, Freshness.applyOne(frame, recipe, outputs.get(i)));
            } finally {
                Freshness.pop();
            }
        }
        return original.call(basin, outputs, fluids, simulate);
    }
}
