// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.syncher;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface EntityDataSerializer<T>
{
    StreamCodec<? super RegistryFriendlyByteBuf, T> codec();
    
    default EntityDataAccessor<T> createAccessor(final int id) {
        return new EntityDataAccessor<T>(id, this);
    }
    
    T copy(final T p0);
    
    default <T> EntityDataSerializer<T> forValueType(final StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        return () -> codec;
    }
    
    public interface ForValueType<T> extends EntityDataSerializer<T>
    {
        default T copy(final T value) {
            return value;
        }
    }
}
