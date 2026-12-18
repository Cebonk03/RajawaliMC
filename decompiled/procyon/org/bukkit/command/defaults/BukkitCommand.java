// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command.defaults;

import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.command.Command;

public abstract class BukkitCommand extends Command
{
    protected BukkitCommand(@NotNull final String name) {
        super(name);
    }
    
    protected BukkitCommand(@NotNull final String name, @NotNull final String description, @NotNull final String usageMessage, @NotNull final List<String> aliases) {
        super(name, description, usageMessage, aliases);
    }
}
