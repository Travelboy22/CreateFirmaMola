package dev.travelboy.createfirmamola;

import com.mojang.serialization.Codec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * The food stacks (one item each) whose age an in-between item carries. Stored on the item so the age
 * survives every step of a sequenced assembly, even across a world reload.
 */
public record CarriedFood(List<ItemStack> sources) {
    public static final Codec<CarriedFood> CODEC =
        ItemStack.CODEC.listOf().xmap(CarriedFood::of, CarriedFood::sources);
    public static final StreamCodec<RegistryFriendlyByteBuf, CarriedFood> STREAM_CODEC =
        ItemStack.LIST_STREAM_CODEC.map(CarriedFood::of, CarriedFood::sources);

    public static CarriedFood of(List<ItemStack> sources) {
        return new CarriedFood(sources.stream().map(s -> s.copyWithCount(1)).toList());
    }

    // ItemStack has no equals(), so compare the stacks by item and components; otherwise two identical
    // items would never count as the same item.
    @Override
    public boolean equals(Object o) {
        return o instanceof CarriedFood other && ItemStack.listMatches(sources, other.sources);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashStackList(sources);
    }
}
