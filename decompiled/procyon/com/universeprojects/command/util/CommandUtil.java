// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command.util;

import net.kyori.adventure.text.serializer.ComponentSerializer;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.bukkit.craftbukkit.CraftWorld;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import org.bukkit.World;
import java.util.List;
import net.kyori.adventure.text.Component;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.commands.CommandSourceStack;
import net.kyori.adventure.text.minimessage.MiniMessage;

public class CommandUtil
{
    private static final MiniMessage MINI_MESSAGE;
    private static final String PREFIX = "<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>";
    
    public static String getPrefix() {
        return "<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>";
    }
    
    public static void sendMessage(final CommandSourceStack source, final String message) {
        final Component component = ((ComponentSerializer<I, Component, String>)CommandUtil.MINI_MESSAGE).deserialize("<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>" + message);
        source.sendSuccess(() -> PaperAdventure.asVanilla(component), true);
    }
    
    public static void sendError(final CommandSourceStack source, final String message) {
        final Component component = ((ComponentSerializer<I, Component, String>)CommandUtil.MINI_MESSAGE).deserialize("<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>" + message);
        source.sendFailure(PaperAdventure.asVanilla(component));
    }
    
    public static List<World> getWorldsFromName(final String worldName) {
        if ("*".equals(worldName)) {
            return Bukkit.getWorlds();
        }
        final World world = Bukkit.getWorld(worldName);
        return (world != null) ? List.of(world) : List.of();
    }
    
    public static World getPlayerWorld(final CommandSourceStack source) {
        final Entity entity = source.getEntity();
        if (entity instanceof final Player player) {
            return player.getWorld();
        }
        return null;
    }
    
    public static int parseDistance(final String arg, final int defaultValue) {
        try {
            final int distance = Integer.parseInt(arg);
            return (distance > 0) ? distance : defaultValue;
        }
        catch (final NumberFormatException e) {
            return defaultValue;
        }
    }
    
    public static ServerLevel getServerLevel(final World world) {
        return ((CraftWorld)world).getHandle();
    }
    
    public static PrimaryLevelData getLevelData(final World world) {
        return getServerLevel(world).serverLevelData;
    }
    
    static {
        MINI_MESSAGE = MiniMessage.miniMessage();
    }
}
