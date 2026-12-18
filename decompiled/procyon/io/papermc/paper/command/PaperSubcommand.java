// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command;

import java.util.Collections;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public interface PaperSubcommand
{
    boolean execute(final CommandSender p0, final String p1, final String[] p2);
    
    default List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        return Collections.emptyList();
    }
    
    default boolean tabCompletes() {
        return true;
    }
}
