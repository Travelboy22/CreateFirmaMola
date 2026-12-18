package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.kinetics.crafter.RecipeGridHandler;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Mechanical crafters: the crafted item gets the age of the oldest food in the grid. */
@Mixin(RecipeGridHandler.class)
abstract class RecipeGridHandlerMixin {
    @ModifyReturnValue(method = "tryToApplyRecipe", at = @At("RETURN"))
    private static ItemStack createfirmamola$ageCrafted(ItemStack result, Level level, RecipeGridHandler.GroupedItems items) {
        if (result == null || result.isEmpty())
            return result;
        Freshness.push(Machine.MECHANICAL_CRAFTER, false, ((GroupedItemsAccessor) items).createfirmamola$grid().values());
        try {
            return Freshness.applyOne(Freshness.current(), null, result);
        } finally {
            Freshness.pop();
        }
    }
}
