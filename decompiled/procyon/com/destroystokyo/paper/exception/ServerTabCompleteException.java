// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import org.bukkit.command.CommandSender;
import org.bukkit.command.Command;

public class ServerTabCompleteException extends ServerCommandException
{
    public ServerTabCompleteException(final String message, final Throwable cause, final Command command, final CommandSender commandSender, final String[] arguments) {
        super(message, cause, command, commandSender, arguments);
    }
    
    public ServerTabCompleteException(final Throwable cause, final Command command, final CommandSender commandSender, final String[] arguments) {
        super(cause, command, commandSender, arguments);
    }
    
    protected ServerTabCompleteException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace, final Command command, final CommandSender commandSender, final String[] arguments) {
        super(message, cause, enableSuppression, writableStackTrace, command, commandSender, arguments);
    }
}
