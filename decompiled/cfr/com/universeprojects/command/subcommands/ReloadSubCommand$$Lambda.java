/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command.subcommands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.universeprojects.command.subcommands.ReloadSubCommand;

final class ReloadSubCommand$$Lambda
implements Command {
    private static transient /* synthetic */ String qWXGwrMKMy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ReloadSubCommand$$Lambda() {
    }

    public int run(CommandContext commandContext) {
        return ReloadSubCommand.execute(commandContext);
    }
}

