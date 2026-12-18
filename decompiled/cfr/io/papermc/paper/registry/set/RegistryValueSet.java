/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.set;

import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.set.RegistryValueSetImpl;
import java.util.Collection;
import java.util.Iterator;
import org.jetbrains.annotations.Unmodifiable;

public sealed interface RegistryValueSet<T>
extends Iterable<T>,
RegistrySet<T>
permits RegistryValueSetImpl {
    @Override
    default public int size() {
        return this.values().size();
    }

    public @Unmodifiable Collection<T> values();

    @Override
    default public Iterator<T> iterator() {
        return this.values().iterator();
    }
}

