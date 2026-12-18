// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import org.bukkit.Registry;
import org.bukkit.Keyed;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface RegistryAccess
{
    default RegistryAccess registryAccess() {
        return RegistryAccessHolder.INSTANCE.orElseThrow(() -> new IllegalStateException("No RegistryAccess implementation found"));
    }
    
    @Deprecated(since = "1.20.6", forRemoval = true)
     <T extends Keyed> Registry<T> getRegistry(final Class<T> p0);
    
     <T extends Keyed> Registry<T> getRegistry(final RegistryKey<T> p0);
}
