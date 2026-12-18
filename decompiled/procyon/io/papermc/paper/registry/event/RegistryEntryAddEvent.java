// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.event;

import io.papermc.paper.registry.tag.Tag;
import org.bukkit.Keyed;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.registry.TypedKey;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.registry.RegistryBuilder;

@ApiStatus.NonExtendable
public interface RegistryEntryAddEvent<T, B extends RegistryBuilder<T>> extends RegistryEvent<T>
{
    B builder();
    
    TypedKey<T> key();
    
     <V extends Keyed> Tag<V> getOrCreateTag(final TagKey<V> p0);
}
