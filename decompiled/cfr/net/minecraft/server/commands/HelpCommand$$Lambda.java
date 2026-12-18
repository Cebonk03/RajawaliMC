/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.HelpCommand;

final class HelpCommand$$Lambda
implements Command {
    private final CommandDispatcher arg$1;
    private static transient /* synthetic */ String DyGntgsknv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HelpCommand$$Lambda(CommandDispatcher commandDispatcher) {
        this.arg$1 = commandDispatcher;
    }

    public int run(CommandContext commandContext) {
        return HelpCommand.lambda$register$3(this.arg$1, commandContext);
    }
}

