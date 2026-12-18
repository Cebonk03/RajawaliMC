/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.PaperPluginsCommand;

final class PaperPluginsCommand$$Lambda
implements Command {
    private final PaperPluginsCommand arg$1;
    private static transient /* synthetic */ String zKiywaizPt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperPluginsCommand$$Lambda(PaperPluginsCommand paperPluginsCommand) {
        this.arg$1 = paperPluginsCommand;
    }

    public int run(CommandContext commandContext) {
        return this.arg$1.execute(commandContext);
    }
}

