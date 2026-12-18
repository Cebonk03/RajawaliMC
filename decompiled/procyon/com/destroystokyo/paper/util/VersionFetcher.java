// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.util;

import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface VersionFetcher
{
    long getCacheTime();
    
    Component getVersionMessage();
    
    @Deprecated
    default Component getVersionMessage(final String serverVersion) {
        return this.getVersionMessage();
    }
    
    @ApiStatus.Internal
    public static class DummyVersionFetcher implements VersionFetcher
    {
        @Override
        public long getCacheTime() {
            return -1L;
        }
        
        @Override
        public Component getVersionMessage() {
            Bukkit.getLogger().warning("Version provider has not been set, cannot check for updates!");
            Bukkit.getLogger().info("Override the default implementation of org.bukkit.UnsafeValues#getVersionFetcher()");
            new Throwable().printStackTrace();
            return Component.text("Unable to check for updates. No version provider set.", NamedTextColor.RED);
        }
    }
}
