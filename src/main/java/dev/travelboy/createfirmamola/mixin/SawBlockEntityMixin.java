package dev.travelboy.createfirmamola.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The saw: Create cutting recipes roll their outputs; stonecutting and woodcutting copy a fixed result. */
@Mixin(SawBlockEntity.class)
abstract class SawBlockEntityMixin {
    @Inject(method = "applyRecipe", at = @At("HEAD"))
    private void createfirmamola$open(CallbackInfo ci) {
        Freshness.push(Machine.SAW, true, ((SawBlockEntity) (Object) this).inventory.getStackInSlot(0));
    }

    @Inject(method = "applyRecipe", at = @At("RETURN"))
    private void createfirmamola$close(CallbackInfo ci) {
        Freshness.pop();
    }

    @WrapOperation(method = "applyRecipe", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/crafting/Recipe;getResultItem(Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack createfirmamola$fixedResult(Recipe<?> recipe, HolderLookup.Provider registries, Operation<ItemStack> original) {
        ItemStack template = original.call(recipe, registries);
        Freshness.Frame frame = Freshness.current();
        return frame == null ? template : Freshness.applyOne(frame, recipe, template);
    }
}
