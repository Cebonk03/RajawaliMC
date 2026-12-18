/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.entry;

import io.papermc.paper.registry.RegistryHolder;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import io.papermc.paper.registry.legacy.DelayedRegistryEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;

public interface RegistryEntry<M, A extends Keyed> {
    public RegistryHolder<A> createRegistryHolder(Registry<M> var1);

    public RegistryEntryMeta<M, A> meta();

    default public RegistryKey<A> apiKey() {
        return this.meta().apiKey();
    }

    default public ResourceKey<? extends Registry<M>> mcKey() {
        return this.meta().mcKey();
    }

    @Deprecated
    default public RegistryEntry<M, A> delayed() {
        return new DelayedRegistryEntry(this);
    }
}

