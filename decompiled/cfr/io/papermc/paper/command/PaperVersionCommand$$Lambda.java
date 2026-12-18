/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import io.papermc.paper.command.PaperVersionCommand;
import java.util.function.BiConsumer;
import org.bukkit.command.CommandSender;

final class PaperVersionCommand$$Lambda
implements BiConsumer {
    private final CommandSender arg$1;
    private static transient /* synthetic */ String BNNBOZffJK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperVersionCommand$$Lambda(CommandSender commandSender) {
        this.arg$1 = commandSender;
    }

    public void accept(Object object, Object object2) {
        PaperVersionCommand.lambda$sendVersion$2(this.arg$1, (PaperVersionCommand.ComputedVersion)object, (Throwable)object2);
    }
}

