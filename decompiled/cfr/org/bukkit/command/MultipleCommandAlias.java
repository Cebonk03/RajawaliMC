/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public class MultipleCommandAlias
extends Command {
    private Command[] commands;
    private static transient /* synthetic */ String jYPTDICMpJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MultipleCommandAlias(@NotNull String name, @NotNull Command[] commands) {
        super(name);
        this.commands = commands;
    }

    @NotNull
    public @NotNull Command @NotNull [] getCommands() {
        return this.commands;
    }

    @Override
    public boolean execute(@NotNull CommandSender sender, @NotNull String commandLabel, @NotNull String[] args) {
        boolean result = false;
        for (Command command : this.commands) {
            result |= command.execute(sender, commandLabel, args);
        }
        return result;
    }
}

