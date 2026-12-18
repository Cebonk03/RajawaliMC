// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import com.google.common.collect.Sets;
import org.intellij.lang.annotations.Subst;
import java.util.Set;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;

@NullMarked
record RegistryKeyImpl<T>(Key key) implements RegistryKey<T> {
    static final Set<RegistryKey<?>> REGISTRY_KEYS;
    
    @Override
    public boolean equals(final Object obj) {
        return obj == this;
    }
    
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
    
    static <T> RegistryKey<T> create(@Subst("some_key") final String key) {
        final RegistryKey<T> registryKey = (RegistryKey<T>)createInternal(key);
        RegistryKeyImpl.REGISTRY_KEYS.add(registryKey);
        return registryKey;
    }
    
    static <T> RegistryKey<T> createInternal(@Subst("some_key") final String key) {
        return new RegistryKeyImpl<T>(Key.key("minecraft", key));
    }
    
    static {
        REGISTRY_KEYS = Sets.newIdentityHashSet();
    }
}
