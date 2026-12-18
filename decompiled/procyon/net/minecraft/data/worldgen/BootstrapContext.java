// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder;
import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.ResourceKey;

public interface BootstrapContext<T>
{
    Holder.Reference<T> register(final ResourceKey<T> p0, final T p1, final Lifecycle p2);
    
    default Holder.Reference<T> register(final ResourceKey<T> key, final T value) {
        return this.register(key, value, Lifecycle.stable());
    }
    
     <S> HolderGetter<S> lookup(final ResourceKey<? extends Registry<? extends S>> p0);
}
