// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.metadata;

import org.bukkit.plugin.Plugin;
import java.util.List;
import org.jetbrains.annotations.NotNull;

@Deprecated
public interface MetadataStore<T>
{
    void setMetadata(@NotNull final T p0, @NotNull final String p1, @NotNull final MetadataValue p2);
    
    @NotNull
    List<MetadataValue> getMetadata(@NotNull final T p0, @NotNull final String p1);
    
    boolean hasMetadata(@NotNull final T p0, @NotNull final String p1);
    
    void removeMetadata(@NotNull final T p0, @NotNull final String p1, @NotNull final Plugin p2);
    
    void invalidateAll(@NotNull final Plugin p0);
}
