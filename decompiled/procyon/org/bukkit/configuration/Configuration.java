// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.configuration;

import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Configuration extends ConfigurationSection
{
    void addDefault(@NotNull final String p0, @Nullable final Object p1);
    
    void addDefaults(@NotNull final Map<String, Object> p0);
    
    void addDefaults(@NotNull final Configuration p0);
    
    void setDefaults(@NotNull final Configuration p0);
    
    @Nullable
    Configuration getDefaults();
    
    @NotNull
    ConfigurationOptions options();
}
