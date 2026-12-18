// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.jetbrains.annotations.NotNull;

public interface CommandExecutor
{
    boolean onCommand(@NotNull final CommandSender p0, @NotNull final Command p1, @NotNull final String p2, @NotNull final String[] p3);
}
