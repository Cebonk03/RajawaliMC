// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.command;

import org.bukkit.command.Command;
import java.util.Map;
import io.papermc.paper.command.brigadier.bukkit.BukkitBrigForwardingMap;
import org.bukkit.Server;
import org.bukkit.command.SimpleCommandMap;

public class CraftCommandMap extends SimpleCommandMap
{
    public CraftCommandMap(final Server server) {
        super(server, BukkitBrigForwardingMap.INSTANCE);
    }
    
    @Override
    public Map<String, Command> getKnownCommands() {
        return this.knownCommands;
    }
}
