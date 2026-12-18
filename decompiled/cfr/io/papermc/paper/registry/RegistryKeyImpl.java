/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import com.google.common.collect.Sets;
import io.papermc.paper.registry.RegistryKey;
import java.util.Set;
import net.kyori.adventure.key.Key;
import org.intellij.lang.annotations.Subst;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
record RegistryKeyImpl<T>(Key key) implements RegistryKey<T>
{
    static final Set<RegistryKey<?>> REGISTRY_KEYS = Sets.newIdentityHashSet();
    private static transient /* synthetic */ String MgmAiUlWka = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean equals(@Nullable Object obj) {
        return obj == this;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    static <T> RegistryKey<T> create(@Subst(value="some_key") String key) {
        RegistryKey<T> registryKey = RegistryKeyImpl.createInternal(key);
        REGISTRY_KEYS.add(registryKey);
        return registryKey;
    }

    static <T> RegistryKey<T> createInternal(@Subst(value="some_key") String key) {
        return new RegistryKeyImpl<T>(Key.key("minecraft", key));
    }
}

