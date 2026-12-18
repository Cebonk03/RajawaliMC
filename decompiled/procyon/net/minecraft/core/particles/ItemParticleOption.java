// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.particles;

import net.minecraft.world.item.Item;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.Codec;

public class ItemParticleOption implements ParticleOptions
{
    private static final Codec<ItemStack> ITEM_CODEC;
    private final ParticleType<ItemParticleOption> type;
    private final ItemStack itemStack;
    
    public static MapCodec<ItemParticleOption> codec(final ParticleType<ItemParticleOption> particleType) {
        return ItemParticleOption.ITEM_CODEC.xmap(stack -> new ItemParticleOption(particleType, stack), itemParticleOption -> itemParticleOption.itemStack).fieldOf("item");
    }
    
    public static StreamCodec<? super RegistryFriendlyByteBuf, ItemParticleOption> streamCodec(final ParticleType<ItemParticleOption> particleType) {
        return ItemStack.STREAM_CODEC.map(itemStack -> new ItemParticleOption(particleType, itemStack), itemParticleOption -> itemParticleOption.itemStack);
    }
    
    public ItemParticleOption(final ParticleType<ItemParticleOption> type, final ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            throw new IllegalArgumentException("Empty stacks are not allowed");
        }
        this.type = type;
        this.itemStack = itemStack;
    }
    
    @Override
    public ParticleType<ItemParticleOption> getType() {
        return this.type;
    }
    
    public ItemStack getItem() {
        return this.itemStack;
    }
    
    static {
        ITEM_CODEC = Codec.withAlternative(ItemStack.SINGLE_ITEM_CODEC, Item.CODEC, ItemStack::new);
    }
}
