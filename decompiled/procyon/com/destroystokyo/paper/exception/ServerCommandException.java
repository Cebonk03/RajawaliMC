// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.exception;

import com.google.common.base.Preconditions;
import org.bukkit.command.CommandSender;
import org.bukkit.command.Command;

public class ServerCommandException extends ServerException
{
    private final Command command;
    private final CommandSender commandSender;
    private final String[] arguments;
    
    public ServerCommandException(final String message, final Throwable cause, final Command command, final CommandSender commandSender, final String[] arguments) {
        super(message, cause);
        this.commandSender = Preconditions.checkNotNull(commandSender, (Object)"commandSender");
        this.arguments = Preconditions.checkNotNull(arguments, (Object)"arguments");
        this.command = Preconditions.checkNotNull(command, (Object)"command");
    }
    
    public ServerCommandException(final Throwable cause, final Command command, final CommandSender commandSender, final String[] arguments) {
        super(cause);
        this.commandSender = Preconditions.checkNotNull(commandSender, (Object)"commandSender");
        this.arguments = Preconditions.checkNotNull(arguments, (Object)"arguments");
        this.command = Preconditions.checkNotNull(command, (Object)"command");
    }
    
    protected ServerCommandException(final String message, final Throwable cause, final boolean enableSuppression, final boolean writableStackTrace, final Command command, final CommandSender commandSender, final String[] arguments) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.commandSender = Preconditions.checkNotNull(commandSender, (Object)"commandSender");
        this.arguments = Preconditions.checkNotNull(arguments, (Object)"arguments");
        this.command = Preconditions.checkNotNull(command, (Object)"command");
    }
    
    public Command getCommand() {
        return this.command;
    }
    
    public CommandSender getCommandSender() {
        return this.commandSender;
    }
    
    public String[] getArguments() {
        return this.arguments;
    }
}
