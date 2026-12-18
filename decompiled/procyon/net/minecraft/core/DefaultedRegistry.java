// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.resources.Identifier;

public interface DefaultedRegistry<T> extends Registry<T>
{
    Identifier getKey(final T p0);
    
    T getValue(final Identifier p0);
    
    T byId(final int p0);
    
    Identifier getDefaultKey();
}
