/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.commands;

import com.mojang.brigadier.ResultConsumer;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.ExecutionCommandSource;

final class ExecutionCommandSource$$Lambda
implements ResultConsumer {
    private static transient /* synthetic */ String WHMoauXwyb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExecutionCommandSource$$Lambda() {
    }

    public void onCommandComplete(CommandContext commandContext, boolean bl, int n) {
        ExecutionCommandSource.lambda$resultConsumer$0(commandContext, bl, n);
    }
}

