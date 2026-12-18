/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.entry;

import io.papermc.paper.registry.RegistryHolder;
import io.papermc.paper.registry.entry.RegistryEntry;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import net.minecraft.core.Registry;
import org.bukkit.Keyed;

record RegistryEntryImpl<M, A extends Keyed>(RegistryEntryMeta<M, A> meta) implements RegistryEntry<M, A>
{
    private static transient /* synthetic */ String QOCvUSDkdE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public RegistryHolder<A> createRegistryHolder(Registry<M> nmsRegistry) {
        return new RegistryHolder.Memoized(() -> this.meta().createApiRegistry(nmsRegistry));
    }
}

