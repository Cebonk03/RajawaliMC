// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.tags;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;

@Deprecated(since = "1.14", forRemoval = true)
public interface CustomItemTagContainer
{
     <T, Z> void setCustomTag(@NotNull final NamespacedKey p0, @NotNull final ItemTagType<T, Z> p1, @NotNull final Z p2);
    
     <T, Z> boolean hasCustomTag(@NotNull final NamespacedKey p0, @NotNull final ItemTagType<T, Z> p1);
    
    @Nullable
     <T, Z> Z getCustomTag(@NotNull final NamespacedKey p0, @NotNull final ItemTagType<T, Z> p1);
    
    void removeCustomTag(@NotNull final NamespacedKey p0);
    
    boolean isEmpty();
    
    @NotNull
    ItemTagAdapterContext getAdapterContext();
}
