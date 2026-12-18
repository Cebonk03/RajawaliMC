/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface VersionFetcher {
    public long getCacheTime();

    public Component getVersionMessage();

    @Deprecated
    default public Component getVersionMessage(String serverVersion) {
        return this.getVersionMessage();
    }

    @ApiStatus.Internal
    public static class DummyVersionFetcher
    implements VersionFetcher {
        private static transient /* synthetic */ String IEwqSkFgaM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public long getCacheTime() {
            return -1L;
        }

        @Override
        public Component getVersionMessage() {
            Bukkit.getLogger().warning("Version provider has not been set, cannot check for updates!");
            Bukkit.getLogger().info("Override the default implementation of org.bukkit.UnsafeValues#getVersionFetcher()");
            new Throwable().printStackTrace();
            return Component.text("Unable to check for updates. No version provider set.", (TextColor)NamedTextColor.RED);
        }
    }
}

