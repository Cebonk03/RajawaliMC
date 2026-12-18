/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.context.CommandContext;
import java.util.List;
import net.minecraft.server.commands.LootCommand;

final class LootCommand$$Lambda
implements LootCommand.DropConsumer {
    private static transient /* synthetic */ String RjWYuiIIso = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LootCommand$$Lambda() {
    }

    public int accept(CommandContext commandContext, List list, LootCommand.Callback callback) {
        return LootCommand.lambda$addTargets$20(commandContext, list, callback);
    }
}

