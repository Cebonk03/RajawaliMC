/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.GameRuleCommand;
import net.minecraft.world.level.gamerules.GameRule;

final class GameRuleCommand$$Lambda
implements Command {
    private final GameRule arg$1;
    private static transient /* synthetic */ String AAlmkdVxlW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private GameRuleCommand$$Lambda(GameRule gameRule) {
        this.arg$1 = gameRule;
    }

    public int run(CommandContext commandContext) {
        return GameRuleCommand.lambda$buildRuleArguments$1(this.arg$1, commandContext);
    }
}

