// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceKey;

public interface WritableRegistry<T> extends Registry<T>
{
    Holder.Reference<T> register(final ResourceKey<T> p0, final T p1, final RegistrationInfo p2);
    
    void bindTag(final TagKey<T> p0, final List<Holder<T>> p1);
    
    boolean isEmpty();
    
    HolderGetter<T> createRegistrationLookup();
}
