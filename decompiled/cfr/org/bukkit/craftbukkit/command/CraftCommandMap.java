/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.command;

import io.papermc.paper.command.brigadier.bukkit.BukkitBrigForwardingMap;
import java.util.Map;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;

public class CraftCommandMap
extends SimpleCommandMap {
    private static transient /* synthetic */ String nojsniCitU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftCommandMap(Server server) {
        super(server, BukkitBrigForwardingMap.INSTANCE);
    }

    @Override
    public Map<String, Command> getKnownCommands() {
        return this.knownCommands;
    }
}

