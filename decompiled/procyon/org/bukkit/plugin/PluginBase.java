// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import org.jetbrains.annotations.NotNull;

public abstract class PluginBase implements Plugin
{
    @Override
    public final int hashCode() {
        return this.getName().hashCode();
    }
    
    @Override
    public final boolean equals(final Object obj) {
        return this == obj || (obj != null && obj instanceof Plugin && this.getName().equals(((Plugin)obj).getName()));
    }
    
    @NotNull
    @Override
    public final String getName() {
        return this.getPluginMeta().getName();
    }
    
    @NotNull
    @Override
    public String namespace() {
        return this.getPluginMeta().namespace();
    }
}
