// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.version;

import org.jetbrains.annotations.NotNull;
import org.bukkit.Bukkit;
import net.kyori.adventure.text.Component;
import com.destroystokyo.paper.util.VersionFetcher;

public class UniverseVersionFetcher implements VersionFetcher
{
    @Override
    public long getCacheTime() {
        return -1L;
    }
    
    @Override
    public Component getVersionMessage() {
        return Component.text("UniverseSpigot-" + Bukkit.getVersion());
    }
    
    @NotNull
    @Override
    public Component getVersionMessage(@NotNull final String serverVersion) {
        return Component.text("UniverseSpigot-" + serverVersion);
    }
}
