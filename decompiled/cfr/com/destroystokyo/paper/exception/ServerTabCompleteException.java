/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.exception;

import com.destroystokyo.paper.exception.ServerCommandException;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

public class ServerTabCompleteException
extends ServerCommandException {
    private static transient /* synthetic */ String VAmBgypiDo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ServerTabCompleteException(String message, Throwable cause, Command command, CommandSender commandSender, String[] arguments) {
        super(message, cause, command, commandSender, arguments);
    }

    public ServerTabCompleteException(Throwable cause, Command command, CommandSender commandSender, String[] arguments) {
        super(cause, command, commandSender, arguments);
    }

    protected ServerTabCompleteException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, Command command, CommandSender commandSender, String[] arguments) {
        super(message, cause, enableSuppression, writableStackTrace, command, commandSender, arguments);
    }
}

