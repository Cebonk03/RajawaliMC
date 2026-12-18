// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.tag;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.Keyed;

@NullMarked
@ApiStatus.Experimental
public interface Tag<T extends Keyed> extends RegistryKeySet<T>
{
    TagKey<T> tagKey();
}
