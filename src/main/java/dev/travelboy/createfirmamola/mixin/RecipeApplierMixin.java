package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.foundation.recipe.RecipeApplier;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Fans (washing, haunting, smoking, blasting), the press on a belt or depot, and the deployer on a belt or
 * depot all turn one stack into outputs here.
 */
@Mixin(RecipeApplier.class)
abstract class RecipeApplierMixin {
    @Inject(method = "applyRecipeOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/crafting/Recipe;Z)Ljava/util/List;",
        at = @At("HEAD"))
    private static void createfirmamola$open(Level level, ItemStack stackIn, Recipe<?> recipe, boolean remainder,
                                             CallbackInfoReturnable<List<ItemStack>> cir) {
        Freshness.pushInheriting(machineFor(recipe), false, stackIn);
    }

    @ModifyReturnValue(method = "applyRecipeOn(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/crafting/Recipe;Z)Ljava/util/List;",
        at = @At("RETURN"))
    private static List<ItemStack> createfirmamola$close(List<ItemStack> outputs, Level level, ItemStack stackIn,
                                                        Recipe<?> recipe, boolean remainder) {
        Freshness.Frame frame = Freshness.current();
        try {
            return frame == null ? outputs : Freshness.applyAll(frame, recipe, outputs);
        } finally {
            Freshness.pop();
        }
    }

    private static Machine machineFor(Recipe<?> recipe) {
        RecipeType<?> type = recipe.getType();
        if (type == AllRecipeTypes.PRESSING.getType())
            return Machine.PRESS;
        if (type == AllRecipeTypes.DEPLOYING.getType() || type == AllRecipeTypes.ITEM_APPLICATION.getType()
            || type == AllRecipeTypes.SANDPAPER_POLISHING.getType())
            return Machine.DEPLOYER;
        if (type == AllRecipeTypes.SPLASHING.getType() || type == AllRecipeTypes.HAUNTING.getType()
            || type == RecipeType.SMOKING || type == RecipeType.BLASTING || type == RecipeType.SMELTING)
            return Machine.FAN;
        return Machine.OTHER;
    }
}
