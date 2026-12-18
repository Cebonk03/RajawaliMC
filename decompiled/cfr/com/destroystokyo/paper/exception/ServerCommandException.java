/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.exception;

import com.destroystokyo.paper.exception.ServerException;
import com.google.common.base.Preconditions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

public class ServerCommandException
extends ServerException {
    private final Command command;
    private final CommandSender commandSender;
    private final String[] arguments;
    private static transient /* synthetic */ String raxyPGUbYY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerCommandException(String message, Throwable cause, Command command, CommandSender commandSender, String[] arguments) {
        super(message, cause);
        this.commandSender = Preconditions.checkNotNull(commandSender, "commandSender");
        this.arguments = Preconditions.checkNotNull(arguments, "arguments");
        this.command = Preconditions.checkNotNull(command, "command");
    }

    public ServerCommandException(Throwable cause, Command command, CommandSender commandSender, String[] arguments) {
        super(cause);
        this.commandSender = Preconditions.checkNotNull(commandSender, "commandSender");
        this.arguments = Preconditions.checkNotNull(arguments, "arguments");
        this.command = Preconditions.checkNotNull(command, "command");
    }

    protected ServerCommandException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, Command command, CommandSender commandSender, String[] arguments) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.commandSender = Preconditions.checkNotNull(commandSender, "commandSender");
        this.arguments = Preconditions.checkNotNull(arguments, "arguments");
        this.command = Preconditions.checkNotNull(command, "command");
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

