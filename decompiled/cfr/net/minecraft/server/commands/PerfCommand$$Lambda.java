/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.PerfCommand;

final class PerfCommand$$Lambda
implements Command {
    private static transient /* synthetic */ String QvIaovGbGn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PerfCommand$$Lambda() {
    }

    public int run(CommandContext commandContext) {
        return PerfCommand.lambda$register$1(commandContext);
    }
}

