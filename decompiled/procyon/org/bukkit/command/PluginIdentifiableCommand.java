// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.jetbrains.annotations.NotNull;
import org.bukkit.plugin.Plugin;

public interface PluginIdentifiableCommand
{
    @NotNull
    Plugin getPlugin();
}
