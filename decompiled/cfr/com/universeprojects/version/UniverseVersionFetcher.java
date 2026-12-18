/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.version;

import com.destroystokyo.paper.util.VersionFetcher;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

public class UniverseVersionFetcher
implements VersionFetcher {
    private static transient /* synthetic */ String yibIkWaudb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public long getCacheTime() {
        return -1L;
    }

    @Override
    public Component getVersionMessage() {
        return Component.text("UniverseSpigot-" + Bukkit.getVersion());
    }

    @Override
    @NotNull
    public Component getVersionMessage(@NotNull String serverVersion) {
        return Component.text("UniverseSpigot-" + serverVersion);
    }
}

