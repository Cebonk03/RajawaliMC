// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

public interface HolderOwner<T>
{
    default boolean canSerializeIn(final HolderOwner<T> owner) {
        return owner == this;
    }
}
