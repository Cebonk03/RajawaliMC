// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.DataFixUtils;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.codec.StreamCodec;

public interface HashedStack
{
    public static final HashedStack EMPTY = new HashedStack() {
        @Override
        public String toString() {
            return "<empty>";
        }
        
        @Override
        public boolean matches(final ItemStack stack, final HashedPatchMap.HashGenerator hashGenerator) {
            return stack.isEmpty();
        }
    };
    public static final StreamCodec<RegistryFriendlyByteBuf, HashedStack> STREAM_CODEC = ByteBufCodecs.optional((StreamCodec<? super RegistryFriendlyByteBuf, ActualItem>)ActualItem.STREAM_CODEC).map(optional -> DataFixUtils.orElse(optional, HashedStack.EMPTY), hashedStack -> {
        Object o;
        if (hashedStack instanceof final ActualItem actualItem) {
            o = Optional.of(actualItem);
        }
        else {
            o = Optional.empty();
        }
        return o;
    });
    
    boolean matches(final ItemStack p0, final HashedPatchMap.HashGenerator p1);
    
    default HashedStack create(final ItemStack stack, final HashedPatchMap.HashGenerator hashGenerator) {
        return stack.isEmpty() ? HashedStack.EMPTY : new ActualItem(stack.getItemHolder(), stack.getCount(), HashedPatchMap.create(stack.getComponentsPatch(), hashGenerator));
    }
    
    record ActualItem(Holder<Item> item, int count, HashedPatchMap components) implements HashedStack {
        public static final StreamCodec<RegistryFriendlyByteBuf, ActualItem> STREAM_CODEC;
        
        @Override
        public boolean matches(final ItemStack stack, final HashedPatchMap.HashGenerator hashGenerator) {
            return this.count == stack.getCount() && this.item.equals(stack.getItemHolder()) && this.components.matches(stack.getComponentsPatch(), hashGenerator);
        }
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super RegistryFriendlyByteBuf, Holder<Object>>)ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Object>>)Registries.ITEM), ActualItem::item, (StreamCodec<? super RegistryFriendlyByteBuf, Integer>)ByteBufCodecs.VAR_INT, ActualItem::count, (StreamCodec<? super RegistryFriendlyByteBuf, HashedPatchMap>)HashedPatchMap.STREAM_CODEC, ActualItem::components, ActualItem::new);
        }
    }
}
