package dev.travelboy.createfirmamola.mixin;

import com.simibubi.create.content.fluids.spout.FillingBySpout;
import dev.travelboy.createfirmamola.Freshness;
import dev.travelboy.createfirmamola.Machine;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The spout fills one item at a time. */
@Mixin(FillingBySpout.class)
abstract class FillingBySpoutMixin {
    @Inject(method = "fillItem", at = @At("HEAD"))
    private static void createfirmamola$open(Level level, int amount, ItemStack stack, FluidStack fluid,
                                             CallbackInfoReturnable<ItemStack> cir) {
        Freshness.push(Machine.SPOUT, true, stack);
    }

    @Inject(method = "fillItem", at = @At("RETURN"))
    private static void createfirmamola$close(Level level, int amount, ItemStack stack, FluidStack fluid,
                                              CallbackInfoReturnable<ItemStack> cir) {
        Freshness.pop();
    }
}
