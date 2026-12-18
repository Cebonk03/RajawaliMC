// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.entry;

import io.papermc.paper.registry.legacy.DelayedRegistryEntry;
import net.minecraft.resources.ResourceKey;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryHolder;
import net.minecraft.core.Registry;
import org.bukkit.Keyed;

public interface RegistryEntry<M, A extends Keyed>
{
    RegistryHolder<A> createRegistryHolder(final Registry<M> p0);
    
    RegistryEntryMeta<M, A> meta();
    
    default RegistryKey<A> apiKey() {
        return this.meta().apiKey();
    }
    
    default ResourceKey<? extends Registry<M>> mcKey() {
        return this.meta().mcKey();
    }
    
    @Deprecated
    default RegistryEntry<M, A> delayed() {
        return new DelayedRegistryEntry<M, A>(this);
    }
}
