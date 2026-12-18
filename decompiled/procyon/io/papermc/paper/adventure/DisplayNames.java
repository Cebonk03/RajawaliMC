// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import org.bukkit.ChatColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.entity.CraftPlayer;

public final class DisplayNames
{
    private DisplayNames() {
    }
    
    public static String getLegacy(final CraftPlayer player) {
        return getLegacy(player.getHandle());
    }
    
    public static String getLegacy(final ServerPlayer player) {
        final String legacy = player.displayName;
        if (legacy != null) {
            return LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName) + ChatColor.getLastColors(player.displayName);
        }
        return LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName);
    }
}
