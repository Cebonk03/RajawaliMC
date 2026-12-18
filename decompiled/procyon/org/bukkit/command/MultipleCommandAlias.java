// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.jetbrains.annotations.NotNull;

public class MultipleCommandAlias extends Command
{
    private Command[] commands;
    
    public MultipleCommandAlias(@NotNull final String name, @NotNull final Command[] commands) {
        super(name);
        this.commands = commands;
    }
    
    @NotNull
    public Command[] getCommands() {
        return this.commands;
    }
    
    @Override
    public boolean execute(@NotNull final CommandSender sender, @NotNull final String commandLabel, @NotNull final String[] args) {
        boolean result = false;
        for (final Command command : this.commands) {
            result |= command.execute(sender, commandLabel, args);
        }
        return result;
    }
}
