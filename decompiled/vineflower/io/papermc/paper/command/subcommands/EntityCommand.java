package io.papermc.paper.command.subcommands;

import com.google.common.collect.Maps;
import io.papermc.paper.FeatureHooks;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.ChunkPos;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class EntityCommand implements PaperSubcommand {
   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      this.listEntities(sender, args);
      return true;
   }

   @Override
   public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
      if (args.length == 1) {
         return CommandUtil.getListMatchingLast(sender, args, "help", "list");
      } else {
         return args.length == 2 ? CommandUtil.getListMatchingLast(sender, args, BuiltInRegistries.ENTITY_TYPE.keySet()) : Collections.emptyList();
      }
   }

   private void listEntities(CommandSender sender, String[] args) {
      if (args.length >= 1 && args[0].toLowerCase(Locale.ROOT).equals("list")) {
         if ("list".equals(args[0].toLowerCase(Locale.ROOT))) {
            String filter = "*";
            if (args.length > 1) {
               if (args[1].toLowerCase(Locale.ROOT).equals("help")) {
                  sender.sendMessage(
                     Component.text("Use /paper entity list [filter] [worldName] to get entity info that matches the optional filter.", NamedTextColor.RED)
                  );
                  return;
               }

               filter = args[1];
            }

            String cleanfilter = filter.replace("?", ".?").replace("*", ".*?");
            Set<Identifier> names = BuiltInRegistries.ENTITY_TYPE.keySet().stream().filter(n -> n.toString().matches(cleanfilter)).collect(Collectors.toSet());
            if (names.isEmpty()) {
               sender.sendMessage(Component.text("Invalid filter, does not match any entities. Use /paper entity list for a proper list", NamedTextColor.RED));
               sender.sendMessage(Component.text("Usage: /paper entity list [filter] [worldName]", NamedTextColor.RED));
               return;
            }

            String worldName;
            if (args.length > 2) {
               worldName = args[2];
            } else {
               if (!(sender instanceof Player)) {
                  sender.sendMessage(Component.text("Please specify the name of a world", NamedTextColor.RED));
                  sender.sendMessage(Component.text("To do so without a filter, specify '*' as the filter", NamedTextColor.RED));
                  sender.sendMessage(Component.text("Usage: /paper entity list [filter] [worldName]", NamedTextColor.RED));
                  return;
               }

               worldName = ((Player)sender).getWorld().getName();
            }

            Map<Identifier, MutablePair<Integer, Map<ChunkPos, Integer>>> list = Maps.newHashMap();
            World bukkitWorld = Bukkit.getWorld(worldName);
            if (bukkitWorld == null) {
               sender.sendMessage(Component.text("Could not load world for " + worldName + ". Please select a valid world.", NamedTextColor.RED));
               sender.sendMessage(Component.text("Usage: /paper entity list [filter] [worldName]", NamedTextColor.RED));
               return;
            }

            ServerLevel world = ((CraftWorld)bukkitWorld).getHandle();
            Map<Identifier, Integer> nonEntityTicking = Maps.newHashMap();
            ServerChunkCache chunkProviderServer = world.getChunkSource();
            FeatureHooks.getAllEntities(world).forEach(e -> {
               Identifier key = EntityType.getKey(e.getType());
               MutablePair<Integer, Map<ChunkPos, Integer>> infox = list.computeIfAbsent(key, k -> MutablePair.of(0, Maps.newHashMap()));
               ChunkPos chunk = e.chunkPosition();
               MutablePair var7x = infox;
               Integer var8x = (Integer)var7x.left;
               var7x.left = (L)(Integer)var7x.left + 1;
               infox.right.put(chunk, infox.right.getOrDefault(chunk, 0) + 1);
               if (!world.isPositionEntityTicking(e.blockPosition()) || e instanceof Marker && !world.paperConfig().entities.markers.tick) {
                  nonEntityTicking.merge(key, 1, Integer::sum);
               }
            });
            if (names.size() == 1) {
               Identifier name = names.iterator().next();
               Pair<Integer, Map<ChunkPos, Integer>> info = list.get(name);
               int nonTicking = nonEntityTicking.getOrDefault(name, 0);
               if (info == null) {
                  sender.sendMessage(Component.text("No entities found.", NamedTextColor.RED));
                  return;
               }

               sender.sendMessage("Entity: " + name + " Total Ticking: " + (info.getLeft() - nonTicking) + ", Total Non-Ticking: " + nonTicking);
               info.getRight()
                  .entrySet()
                  .stream()
                  .sorted((a, b) -> !a.getValue().equals(b.getValue()) ? b.getValue() - a.getValue() : a.getKey().toString().compareTo(b.getKey().toString()))
                  .limit(10L)
                  .forEach(
                     e -> {
                        int x = (e.getKey().x << 4) + 8;
                        int z = (e.getKey().z << 4) + 8;
                        Component message = ((TextComponent)Component.text(
                                 "  "
                                    + e.getValue()
                                    + ": "
                                    + e.getKey().x
                                    + ", "
                                    + e.getKey().z
                                    + (chunkProviderServer.isPositionTicking(e.getKey().toLong()) ? " (Ticking)" : " (Non-Ticking)")
                              )
                              .hoverEvent(HoverEvent.showText(Component.text("Click to teleport to chunk", NamedTextColor.GREEN))))
                           .clickEvent(
                              ClickEvent.clickEvent(
                                 ClickEvent.Action.RUN_COMMAND,
                                 "/minecraft:execute as @s in "
                                    + world.getWorld().getKey()
                                    + " run tp "
                                    + x
                                    + " "
                                    + (world.getWorld().getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING) + 1)
                                    + " "
                                    + z
                              )
                           );
                        sender.sendMessage(message);
                     }
                  );
            } else {
               List<Pair<Identifier, Integer>> info = list.entrySet()
                  .stream()
                  .filter(e -> names.contains(e.getKey()))
                  .map(e -> Pair.of(e.getKey(), (Integer)e.getValue().left))
                  .sorted((a, b) -> !a.getRight().equals(b.getRight()) ? b.getRight() - a.getRight() : a.getKey().toString().compareTo(b.getKey().toString()))
                  .toList();
               if (info.isEmpty()) {
                  sender.sendMessage(Component.text("No entities found.", NamedTextColor.RED));
                  return;
               }

               int count = info.stream().mapToInt(Pair::getRight).sum();
               int nonTickingCount = nonEntityTicking.values().stream().mapToInt(Integer::intValue).sum();
               sender.sendMessage("Total Ticking: " + (count - nonTickingCount) + ", Total Non-Ticking: " + nonTickingCount);
               info.forEach(e -> {
                  int nonTicking = nonEntityTicking.getOrDefault(e.getKey(), 0);
                  sender.sendMessage("  " + (e.getValue() - nonTicking) + " (" + nonTicking + ") : " + e.getKey());
               });
               sender.sendMessage("* First number is ticking entities, second number is non-ticking entities");
            }
         }
      } else {
         sender.sendMessage(Component.text("Use /paper entity [list] help for more information on a specific command", NamedTextColor.RED));
      }
   }
}
