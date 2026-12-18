// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import java.util.Iterator;
import org.bukkit.Registry;
import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.Keyed;

@ApiStatus.NonExtendable
public non-sealed interface RegistryKeySet<T extends Keyed> extends Iterable<TypedKey<T>>, RegistrySet<T>
{
    default int size() {
        return this.values().size();
    }
    
    Collection<TypedKey<T>> values();
    
    Collection<T> resolve(final Registry<T> p0);
    
    boolean contains(final TypedKey<T> p0);
    
    default Iterator<TypedKey<T>> iterator() {
        return this.values().iterator();
    }
}
