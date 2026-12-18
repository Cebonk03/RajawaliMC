// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.jetbrains.annotations.Nullable;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface TabCompleter
{
    @Nullable
    List<String> onTabComplete(@NotNull final CommandSender p0, @NotNull final Command p1, @NotNull final String p2, @NotNull final String[] p3);
}
