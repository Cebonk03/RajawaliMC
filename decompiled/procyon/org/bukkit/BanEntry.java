// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.jetbrains.annotations.Nullable;
import java.util.Date;
import org.jetbrains.annotations.NotNull;

public interface BanEntry<T>
{
    @Deprecated(since = "1.20.1")
    @NotNull
    String getTarget();
    
    @NotNull
    T getBanTarget();
    
    @NotNull
    Date getCreated();
    
    void setCreated(@NotNull final Date p0);
    
    @NotNull
    String getSource();
    
    void setSource(@NotNull final String p0);
    
    @Nullable
    Date getExpiration();
    
    void setExpiration(@Nullable final Date p0);
    
    @Nullable
    String getReason();
    
    void setReason(@Nullable final String p0);
    
    void save();
    
    void remove();
}
