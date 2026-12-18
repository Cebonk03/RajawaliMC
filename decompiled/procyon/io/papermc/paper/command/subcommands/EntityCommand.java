// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.World;
import org.bukkit.HeightMap;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.event.HoverEvent;
import net.minecraft.world.level.ChunkPos;
import org.apache.commons.lang3.tuple.Pair;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Marker;
import java.util.Map;
import org.apache.commons.lang3.tuple.MutablePair;
import net.minecraft.world.entity.EntityType;
import io.papermc.paper.FeatureHooks;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.Bukkit;
import com.google.common.collect.Maps;
import org.bukkit.entity.Player;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.resources.Identifier;
import java.util.Set;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.Locale;
import java.util.Collections;
import java.util.Collection;
import net.minecraft.core.registries.BuiltInRegistries;
import io.papermc.paper.command.CommandUtil;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class EntityCommand implements PaperSubcommand
{
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        this.listEntities(sender, args);
        return true;
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        if (args.length == 1) {
            return CommandUtil.getListMatchingLast(sender, args, "help", "list");
        }
        if (args.length == 2) {
            return CommandUtil.getListMatchingLast(sender, args, BuiltInRegistries.ENTITY_TYPE.keySet());
        }
        return Collections.emptyList();
    }
    
    private void listEntities(final CommandSender sender, final String[] args) {
        if (args.length < 1 || !args[0].toLowerCase(Locale.ROOT).equals("list")) {
            sender.sendMessage(Component.text("Use /paper entity [list] help for more information on a specific command", NamedTextColor.RED));
            return;
        }
        if ("list".equals(args[0].toLowerCase(Locale.ROOT))) {
            String filter = "*";
            if (args.length > 1) {
                if (args[1].toLowerCase(Locale.ROOT).equals("help")) {
                    sender.sendMessage(Component.text("Use /paper entity list [filter] [worldName] to get entity info that matches the optional filter.", NamedTextColor.RED));
                    return;
                }
                filter = args[1];
            }
            final String cleanfilter = filter.replace("?", ".?").replace("*", ".*?");
            final Set<Identifier> names = BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(n -> n.toString().matches(cleanfilter)).collect((Collector<? super Object, ?, Set<Identifier>>)Collectors.toSet());
            if (names.isEmpty()) {
                sender.sendMessage(Component.text("Invalid filter, does not match any entities. Use /paper entity list for a proper list", NamedTextColor.RED));
                sender.sendMessage(Component.text("Usage: /paper entity list [filter] [worldName]", NamedTextColor.RED));
                return;
            }
            String worldName;
            if (args.length > 2) {
                worldName = args[2];
            }
            else {
                if (!(sender instanceof Player)) {
                    sender.sendMessage(Component.text("Please specify the name of a world", NamedTextColor.RED));
                    sender.sendMessage(Component.text("To do so without a filter, specify '*' as the filter", NamedTextColor.RED));
                    sender.sendMessage(Component.text("Usage: /paper entity list [filter] [worldName]", NamedTextColor.RED));
                    return;
                }
                worldName = ((Player)sender).getWorld().getName();
            }
            final Map<Identifier, MutablePair<Integer, Map<ChunkPos, Integer>>> list = (Map<Identifier, MutablePair<Integer, Map<ChunkPos, Integer>>>)Maps.newHashMap();
            final World bukkitWorld = Bukkit.getWorld(worldName);
            if (bukkitWorld == null) {
                sender.sendMessage(Component.text("Could not load world for " + worldName + ". Please select a valid world.", (TextColor)NamedTextColor.RED));
                sender.sendMessage(Component.text("Usage: /paper entity list [filter] [worldName]", NamedTextColor.RED));
                return;
            }
            final ServerLevel world = ((CraftWorld)bukkitWorld).getHandle();
            final Map<Identifier, Integer> nonEntityTicking = (Map<Identifier, Integer>)Maps.newHashMap();
            final ServerChunkCache chunkProviderServer = world.getChunkSource();
            FeatureHooks.getAllEntities(world).forEach(e -> {
                final Identifier key = EntityType.getKey(e.getType());
                final MutablePair<Integer, Map<ChunkPos, Integer>> info3 = (MutablePair<Integer, Map<ChunkPos, Integer>>)list.computeIfAbsent(key, k -> MutablePair.of((Object)0, (Object)Maps.newHashMap()));
                final ChunkPos chunk = e.chunkPosition();
                final MutablePair mutablePair;
                final Integer n2 = (Integer)mutablePair.left;
                mutablePair.left = (int)mutablePair.left + 1;
                ((Map)info3.right).put(chunk, ((Map)info3.right).getOrDefault(chunk, 0) + 1);
                if (!world.isPositionEntityTicking(e.blockPosition()) || (e instanceof Marker && !world.paperConfig().entities.markers.tick)) {
                    nonEntityTicking.merge(key, 1, Integer::sum);
                }
                return;
            });
            if (names.size() == 1) {
                final Identifier name = names.iterator().next();
                final Pair<Integer, Map<ChunkPos, Integer>> info = (Pair)list.get(name);
                final int nonTicking = nonEntityTicking.getOrDefault(name, 0);
                if (info == null) {
                    sender.sendMessage(Component.text("No entities found.", NamedTextColor.RED));
                    return;
                }
                sender.sendMessage("Entity: " + String.valueOf(name) + " Total Ticking: " + (info.getLeft() - nonTicking) + ", Total Non-Ticking: " + nonTicking);
                info.getRight().entrySet().stream().sorted((a, b) -> a.getValue().equals(b.getValue()) ? a.getKey().toString().compareTo(b.getKey().toString()) : (b.getValue() - a.getValue())).limit(10L).forEach(e -> {
                    final int x = (e.getKey().x << 4) + 8;
                    final int z = (e.getKey().z << 4) + 8;
                    final Component message = Component.text("  " + String.valueOf(e.getValue()) + ": " + e.getKey().x + ", " + e.getKey().z + (chunkProviderServer.isPositionTicking(e.getKey().toLong()) ? " (Ticking)" : " (Non-Ticking)")).hoverEvent((HoverEventSource<?>)HoverEvent.showText(Component.text("Click to teleport to chunk", NamedTextColor.GREEN))).clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/minecraft:execute as @s in " + String.valueOf(world.getWorld().getKey()) + " run tp " + x + " " + (world.getWorld().getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING) + 1) + " " + z));
                    sender.sendMessage(message);
                });
            }
            else {
                final List<Pair<Identifier, Integer>> info2 = list.entrySet().stream().filter(e -> names.contains(e.getKey())).map(e -> Pair.of((Object)e.getKey(), e.getValue().left)).sorted((a, b) -> a.getRight().equals(b.getRight()) ? a.getKey().toString().compareTo(b.getKey().toString()) : (b.getRight() - a.getRight())).toList();
                if (info2.isEmpty()) {
                    sender.sendMessage(Component.text("No entities found.", NamedTextColor.RED));
                    return;
                }
                final int count = info2.stream().mapToInt(Pair::getRight).sum();
                final int nonTickingCount = nonEntityTicking.values().stream().mapToInt(Integer::intValue).sum();
                sender.sendMessage("Total Ticking: " + (count - nonTickingCount) + ", Total Non-Ticking: " + nonTickingCount);
                info2.forEach(e -> {
                    final int nonTicking2 = nonEntityTicking.getOrDefault(e.getKey(), 0);
                    sender.sendMessage("  " + (e.getValue() - nonTicking2) + " (" + nonTicking2 + ") : " + String.valueOf(e.getKey()));
                    return;
                });
                sender.sendMessage("* First number is ticking entities, second number is non-ticking entities");
            }
        }
    }
}
