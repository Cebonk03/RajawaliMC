/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure;

import java.util.HashSet;
import java.util.Set;
import net.kyori.adventure.audience.Audience;
import net.minecraft.server.MinecraftServer;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.util.LazyHashSet;
import org.bukkit.craftbukkit.util.LazyPlayerSet;
import org.bukkit.entity.Player;

final class LazyChatAudienceSet
extends LazyHashSet<Audience> {
    private final MinecraftServer server;
    private static transient /* synthetic */ String hEznjqPtiX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LazyChatAudienceSet(MinecraftServer server) {
        this.server = server;
    }

    @Override
    protected Set<Audience> makeReference() {
        Set<Player> playerSet = LazyPlayerSet.makePlayerSet(this.server);
        HashSet<Audience> audiences = new HashSet<Audience>(playerSet);
        audiences.add((Player)((Object)Bukkit.getConsoleSender()));
        return audiences;
    }
}

