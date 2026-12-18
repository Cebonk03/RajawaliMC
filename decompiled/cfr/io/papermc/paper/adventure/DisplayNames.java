/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.adventure;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.entity.CraftPlayer;

public final class DisplayNames {
    private static transient /* synthetic */ String QKEPgEJufD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private DisplayNames() {
    }

    public static String getLegacy(CraftPlayer player) {
        return DisplayNames.getLegacy(player.getHandle());
    }

    public static String getLegacy(ServerPlayer player) {
        String legacy = player.displayName;
        if (legacy != null) {
            return LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName) + ChatColor.getLastColors(player.displayName);
        }
        return LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName);
    }
}

