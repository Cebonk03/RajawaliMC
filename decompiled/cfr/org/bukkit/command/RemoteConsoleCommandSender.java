/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.command;

import java.net.SocketAddress;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public interface RemoteConsoleCommandSender
extends CommandSender {
    @NotNull
    public SocketAddress getAddress();
}

