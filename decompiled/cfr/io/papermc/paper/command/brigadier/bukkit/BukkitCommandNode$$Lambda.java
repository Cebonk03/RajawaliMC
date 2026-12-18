/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.brigadier.bukkit;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.bukkit.BukkitCommandNode;
import java.util.function.Predicate;
import org.bukkit.command.Command;

final class BukkitCommandNode$$Lambda
implements Predicate {
    private final Command arg$1;
    private static transient /* synthetic */ String MsUlfMDWvn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private BukkitCommandNode$$Lambda(Command command) {
        this.arg$1 = command;
    }

    public boolean test(Object object) {
        return BukkitCommandNode.lambda$new$0(this.arg$1, (CommandSourceStack)object);
    }
}

