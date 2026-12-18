/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.context.CommandContext;
import java.util.Collection;
import java.util.function.Function;
import net.minecraft.server.commands.ExecuteCommand;

final class ExecuteCommand$$Lambda
implements RedirectModifier {
    private final Function arg$1;
    private static transient /* synthetic */ String ynVLwNbYEH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ExecuteCommand$$Lambda(Function function) {
        this.arg$1 = function;
    }

    public Collection apply(CommandContext commandContext) {
        return ExecuteCommand.lambda$expandOneToManyEntityRelation$77(this.arg$1, commandContext);
    }
}

