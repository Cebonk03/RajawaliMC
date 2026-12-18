// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.legacy;

import io.papermc.paper.registry.RegistryHolder;
import net.minecraft.core.Registry;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import io.papermc.paper.registry.entry.RegistryEntry;
import org.bukkit.Keyed;

record DelayedRegistryEntry<M, A extends Keyed>(RegistryEntry<M, A> delegate) implements RegistryEntry<M, A> {
    @Override
    public RegistryEntryMeta<M, A> meta() {
        return this.delegate.meta();
    }
    
    @Override
    public RegistryHolder<A> createRegistryHolder(final Registry<M> nmsRegistry) {
        return this.delegate.createRegistryHolder(nmsRegistry);
    }
}
