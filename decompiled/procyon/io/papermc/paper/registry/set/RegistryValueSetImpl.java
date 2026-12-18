// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.set;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import io.papermc.paper.registry.RegistryKey;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
record RegistryValueSetImpl<T>(RegistryKey<T> registryKey, List<T> values) implements RegistryValueSet<T> {
    RegistryValueSetImpl {
        values = List.copyOf((Collection<? extends T>)values);
    }
    
    static <T> RegistryValueSet<T> create(final RegistryKey<T> registryKey, final Iterable<? extends T> values) {
        return new RegistryValueSetImpl<T>(registryKey, (List<T>)Lists.newArrayList((Iterable<?>)values));
    }
}
