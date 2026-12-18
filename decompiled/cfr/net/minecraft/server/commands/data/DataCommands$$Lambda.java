/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands.data;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.commands.data.DataCommands;

final class DataCommands$$Lambda
implements Command {
    private final DataCommands.DataProvider arg$1;
    private final DataCommands.DataManipulator arg$2;
    private static transient /* synthetic */ String dCNOAzcZJW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DataCommands$$Lambda(DataCommands.DataProvider dataProvider, DataCommands.DataManipulator dataManipulator) {
        this.arg$1 = dataProvider;
        this.arg$2 = dataManipulator;
    }

    public int run(CommandContext commandContext) {
        return DataCommands.lambda$decorateModification$35(this.arg$1, this.arg$2, commandContext);
    }
}

