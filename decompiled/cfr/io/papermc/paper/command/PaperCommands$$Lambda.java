/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import io.papermc.paper.command.PaperCommands;
import java.util.function.BiConsumer;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;

final class PaperCommands$$Lambda
implements BiConsumer {
    private final MinecraftServer arg$1;
    private static transient /* synthetic */ String izBJiNgmcZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperCommands$$Lambda(MinecraftServer minecraftServer) {
        this.arg$1 = minecraftServer;
    }

    public void accept(Object object, Object object2) {
        PaperCommands.lambda$registerCommands$0(this.arg$1, (String)object, (Command)object2);
    }
}

