// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.metadata;

import org.bukkit.plugin.Plugin;
import java.util.List;
import org.jetbrains.annotations.NotNull;

@Deprecated
public interface Metadatable
{
    void setMetadata(@NotNull final String p0, @NotNull final MetadataValue p1);
    
    @NotNull
    List<MetadataValue> getMetadata(@NotNull final String p0);
    
    boolean hasMetadata(@NotNull final String p0);
    
    void removeMetadata(@NotNull final String p0, @NotNull final Plugin p1);
}
