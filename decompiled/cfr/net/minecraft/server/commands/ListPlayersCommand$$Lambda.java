/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.ListPlayersCommand;

final class ListPlayersCommand$$Lambda
implements Command {
    private static transient /* synthetic */ String TcCImpkwQL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ListPlayersCommand$$Lambda() {
    }

    public int run(CommandContext commandContext) {
        return ListPlayersCommand.lambda$register$1(commandContext);
    }
}

