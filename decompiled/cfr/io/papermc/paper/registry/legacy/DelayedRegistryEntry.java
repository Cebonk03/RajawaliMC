/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.legacy;

import io.papermc.paper.registry.RegistryHolder;
import io.papermc.paper.registry.entry.RegistryEntry;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import net.minecraft.core.Registry;
import org.bukkit.Keyed;

public record DelayedRegistryEntry<M, A extends Keyed>(RegistryEntry<M, A> delegate) implements RegistryEntry<M, A>
{
    private static transient /* synthetic */ String ftHCNjsmcI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public RegistryEntryMeta<M, A> meta() {
        return this.delegate.meta();
    }

    @Override
    public RegistryHolder<A> createRegistryHolder(Registry<M> nmsRegistry) {
        return this.delegate.createRegistryHolder(nmsRegistry);
    }
}

