package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import dev.travelboy.createfirmamola.Freshness;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Every Create processing recipe rolls its outputs here: give them the age of the open frame's inputs. */
@Mixin(ProcessingRecipe.class)
abstract class ProcessingRecipeMixin {
    @ModifyReturnValue(method = "rollResults(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/util/List;", at = @At("RETURN"))
    private List<ItemStack> createfirmamola$keepFoodAge(List<ItemStack> results) {
        return Freshness.onRolled((Recipe<?>) (Object) this, results);
    }
}
