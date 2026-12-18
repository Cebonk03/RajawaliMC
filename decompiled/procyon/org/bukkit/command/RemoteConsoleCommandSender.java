// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.command;

import org.jetbrains.annotations.NotNull;
import java.net.SocketAddress;

public interface RemoteConsoleCommandSender extends CommandSender
{
    @NotNull
    SocketAddress getAddress();
}
