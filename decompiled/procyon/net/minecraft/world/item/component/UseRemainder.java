// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.component;

import net.minecraft.network.codec.ByteBufCodecs;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;

record UseRemainder(ItemStack convertInto) {
    public static final Codec<UseRemainder> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, UseRemainder> STREAM_CODEC;
    
    public ItemStack convertIntoRemainder(final ItemStack stack, final int count, final boolean hasInfiniteMaterials, final OnExtraCreatedRemainder onExtraCreated) {
        if (hasInfiniteMaterials) {
            return stack;
        }
        if (stack.getCount() >= count) {
            return stack;
        }
        final ItemStack itemStack = this.convertInto.copy();
        if (stack.isEmpty()) {
            return itemStack;
        }
        onExtraCreated.apply(itemStack);
        return stack;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final UseRemainder useRemainder = (UseRemainder)other;
            return ItemStack.matches(this.convertInto, useRemainder.convertInto);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(this.convertInto);
    }
    
    static {
        CODEC = ItemStack.CODEC.xmap((Function<? super ItemStack, ? extends UseRemainder>)UseRemainder::new, (Function<? super UseRemainder, ? extends ItemStack>)UseRemainder::convertInto);
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, ItemStack>)ItemStack.STREAM_CODEC.apply(ByteBufCodecs::increaseDepth), UseRemainder::convertInto, UseRemainder::new);
    }
    
    @FunctionalInterface
    public interface OnExtraCreatedRemainder
    {
        void apply(final ItemStack p0);
    }
}
