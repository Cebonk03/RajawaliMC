package io.papermc.paper.command.subcommands;

import com.google.common.collect.ImmutableMap;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.entity.Player;
import org.bukkit.generator.WorldInfo;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class MobcapsCommand implements PaperSubcommand {
   static final Map<MobCategory, TextColor> MOB_CATEGORY_COLORS = ImmutableMap.<MobCategory, TextColor>builder()
      .put(MobCategory.MONSTER, NamedTextColor.RED)
      .put(MobCategory.CREATURE, NamedTextColor.GREEN)
      .put(MobCategory.AMBIENT, NamedTextColor.GRAY)
      .put(MobCategory.AXOLOTLS, TextColor.color(7546111))
      .put(MobCategory.UNDERGROUND_WATER_CREATURE, TextColor.color(3490278))
      .put(MobCategory.WATER_CREATURE, TextColor.color(28415))
      .put(MobCategory.WATER_AMBIENT, TextColor.color(46079))
      .put(MobCategory.MISC, TextColor.color(6513507))
      .build();

   @Override
   public boolean execute(CommandSender sender, String subCommand, String[] args) {
      switch (subCommand) {
         case "mobcaps":
            this.printMobcaps(sender, args);
            break;
         case "playermobcaps":
            this.printPlayerMobcaps(sender, args);
      }

      return true;
   }

   @Override
   public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
      return switch (subCommand) {
         case "mobcaps" -> CommandUtil.getListMatchingLast(sender, args, this.suggestMobcaps(args));
         case "playermobcaps" -> CommandUtil.getListMatchingLast(sender, args, this.suggestPlayerMobcaps(sender, args));
         default -> throw new IllegalArgumentException();
      };
   }

   private List<String> suggestMobcaps(String[] args) {
      if (args.length == 1) {
         List<String> worlds = new ArrayList<>(Bukkit.getWorlds().stream().map(WorldInfo::getName).toList());
         worlds.add("*");
         return worlds;
      } else {
         return Collections.emptyList();
      }
   }

   private List<String> suggestPlayerMobcaps(CommandSender sender, String[] args) {
      if (args.length != 1) {
         return Collections.emptyList();
      }

      List<String> list = new ArrayList<>();

      for (Player player : Bukkit.getOnlinePlayers()) {
         if (!(sender instanceof Player senderPlayer && !senderPlayer.canSee(player))) {
            list.add(player.getName());
         }
      }

      return list;
   }

   private void printMobcaps(CommandSender sender, String[] args) {
      List<World> worlds;
      if (args.length == 0) {
         if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Must specify a world! ex: '/paper mobcaps world'", NamedTextColor.RED));
            return;
         }

         worlds = List.of(player.getWorld());
      } else {
         if (args.length != 1) {
            sender.sendMessage(Component.text("Too many arguments!", NamedTextColor.RED));
            return;
         }

         String input = args[0];
         if (input.equals("*")) {
            worlds = Bukkit.getWorlds();
         } else {
            World world = Bukkit.getWorld(input);
            if (world == null) {
               sender.sendMessage(Component.text("'" + input + "' is not a valid world!", NamedTextColor.RED));
               return;
            }

            worlds = List.of(world);
         }
      }

      for (World world : worlds) {
         ServerLevel level = ((CraftWorld)world).getHandle();
         NaturalSpawner.SpawnState state = level.getChunkSource().getLastSpawnState();
         int chunks;
         if (state == null) {
            chunks = 0;
         } else {
            chunks = state.getSpawnableChunkCount();
         }

         sender.sendMessage(
            Component.join(
               JoinConfiguration.noSeparators(),
               Component.text("Mobcaps for world: "),
               Component.text(world.getName(), NamedTextColor.AQUA),
               Component.text(" (" + chunks + " spawnable chunks)")
            )
         );
         sender.sendMessage(
            createMobcapsComponent(
               category -> state == null ? 0 : state.getMobCategoryCounts().getOrDefault(category, 0),
               category -> NaturalSpawner.globalLimitForCategory(level, category, chunks)
            )
         );
      }
   }

   private void printPlayerMobcaps(CommandSender sender, String[] args) {
      Player player;
      if (args.length == 0) {
         if (!(sender instanceof Player pl)) {
            sender.sendMessage(Component.text("Must specify a player! ex: '/paper playermobcount playerName'", NamedTextColor.RED));
            return;
         }

         player = pl;
      } else {
         if (args.length != 1) {
            sender.sendMessage(Component.text("Too many arguments!", NamedTextColor.RED));
            return;
         }

         String input = args[0];
         player = Bukkit.getPlayerExact(input);
         if (player == null) {
            sender.sendMessage(Component.text("Could not find player named '" + input + "'", NamedTextColor.RED));
            return;
         }
      }

      ServerPlayer serverPlayer = ((CraftPlayer)player).getHandle();
      ServerLevel level = serverPlayer.level();
      if (!level.paperConfig().entities.spawning.perPlayerMobSpawns) {
         sender.sendMessage(Component.text("Use '/paper mobcaps' for worlds where per-player mob spawning is disabled.", NamedTextColor.RED));
      } else {
         sender.sendMessage(
            Component.join(JoinConfiguration.noSeparators(), Component.text("Mobcaps for player: "), Component.text(player.getName(), NamedTextColor.GREEN))
         );
         sender.sendMessage(
            createMobcapsComponent(
               category -> level.chunkSource.chunkMap.getMobCountNear(serverPlayer, category),
               category -> level.getWorld().getSpawnLimitUnsafe(CraftSpawnCategory.toBukkit(category))
            )
         );
      }
   }

   private static Component createMobcapsComponent(ToIntFunction<MobCategory> countGetter, ToIntFunction<MobCategory> limitGetter) {
      return MOB_CATEGORY_COLORS.entrySet()
         .stream()
         .map(
            entry -> {
               MobCategory category = entry.getKey();
               TextColor color = entry.getValue();
               Component categoryHover = Component.join(
                  JoinConfiguration.noSeparators(),
                  Component.text("Entity types in category ", TextColor.color(14737632)),
                  Component.text(category.getName(), color),
                  Component.text(':', NamedTextColor.GRAY),
                  Component.newline(),
                  Component.newline(),
                  BuiltInRegistries.ENTITY_TYPE
                     .entrySet()
                     .stream()
                     .filter(it -> it.getValue().getCategory() == category)
                     .map(it -> Component.translatable(it.getValue().getDescriptionId()))
                     .collect(Component.toComponent(Component.text(", ", NamedTextColor.GRAY)))
               );
               Component categoryComponent = Component.text().content("  " + category.getName()).color(color).hoverEvent(categoryHover).build();
               TextComponent.Builder builder = Component.text().append(categoryComponent, Component.text(": ", NamedTextColor.GRAY));
               int limit = limitGetter.applyAsInt(category);
               if (limit != -1) {
                  builder.append(Component.text(countGetter.applyAsInt(category)), Component.text("/", NamedTextColor.GRAY), Component.text(limit));
               } else {
                  builder.append(
                     Component.text()
                        .append(Component.text('n'), Component.text("/", NamedTextColor.GRAY), Component.text('a'))
                        .hoverEvent(Component.text("This category does not naturally spawn."))
                  );
               }

               return builder;
            }
         )
         .map(ComponentLike::asComponent)
         .collect(Component.toComponent(Component.newline()));
   }
}
