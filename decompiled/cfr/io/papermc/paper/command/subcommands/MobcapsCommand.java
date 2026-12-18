/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.subcommands;

import com.google.common.collect.ImmutableMap;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentBuilder;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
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
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class MobcapsCommand
implements PaperSubcommand {
    static final Map<MobCategory, TextColor> MOB_CATEGORY_COLORS = ImmutableMap.builder().put(MobCategory.MONSTER, NamedTextColor.RED).put(MobCategory.CREATURE, NamedTextColor.GREEN).put(MobCategory.AMBIENT, NamedTextColor.GRAY).put(MobCategory.AXOLOTLS, (NamedTextColor)TextColor.color(7546111)).put(MobCategory.UNDERGROUND_WATER_CREATURE, (NamedTextColor)TextColor.color(3490278)).put(MobCategory.WATER_CREATURE, (NamedTextColor)TextColor.color(28415)).put(MobCategory.WATER_AMBIENT, (NamedTextColor)TextColor.color(46079)).put(MobCategory.MISC, (NamedTextColor)TextColor.color(0x636363)).build();
    private static transient /* synthetic */ String wEABAGmGlD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean execute(CommandSender sender, String subCommand, String[] args) {
        switch (subCommand) {
            case "mobcaps": {
                this.printMobcaps(sender, args);
                break;
            }
            case "playermobcaps": {
                this.printPlayerMobcaps(sender, args);
            }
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
            ArrayList<String> worlds = new ArrayList<String>(Bukkit.getWorlds().stream().map(WorldInfo::getName).toList());
            worlds.add("*");
            return worlds;
        }
        return Collections.emptyList();
    }

    private List<String> suggestPlayerMobcaps(CommandSender sender, String[] args) {
        if (args.length == 1) {
            ArrayList<String> list = new ArrayList<String>();
            for (Player player : Bukkit.getOnlinePlayers()) {
                Player senderPlayer;
                if (sender instanceof Player && !(senderPlayer = (Player)sender).canSee(player)) continue;
                list.add(player.getName());
            }
            return list;
        }
        return Collections.emptyList();
    }

    /*
     * Enabled aggressive block sorting
     */
    private void printMobcaps(CommandSender sender, String[] args) {
        World world;
        List<World> worlds;
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Component.text("Must specify a world! ex: '/paper mobcaps world'", (TextColor)NamedTextColor.RED));
                return;
            }
            Player player = (Player)sender;
            worlds = List.of(player.getWorld());
        } else {
            if (args.length != 1) {
                sender.sendMessage(Component.text("Too many arguments!", (TextColor)NamedTextColor.RED));
                return;
            }
            String input = args[0];
            if (input.equals("*")) {
                worlds = Bukkit.getWorlds();
            } else {
                world = Bukkit.getWorld(input);
                if (world == null) {
                    sender.sendMessage(Component.text("'" + input + "' is not a valid world!", (TextColor)NamedTextColor.RED));
                    return;
                }
                worlds = List.of(world);
            }
        }
        Iterator<World> iterator = worlds.iterator();
        while (iterator.hasNext()) {
            world = iterator.next();
            ServerLevel level = ((CraftWorld)world).getHandle();
            @Nullable NaturalSpawner.SpawnState state = level.getChunkSource().getLastSpawnState();
            int chunks = state == null ? 0 : state.getSpawnableChunkCount();
            sender.sendMessage(Component.join(JoinConfiguration.noSeparators(), Component.text("Mobcaps for world: "), Component.text(world.getName(), (TextColor)NamedTextColor.AQUA), Component.text(" (" + chunks + " spawnable chunks)")));
            sender.sendMessage(MobcapsCommand.createMobcapsComponent(category -> {
                if (state == null) {
                    return 0;
                }
                return state.getMobCategoryCounts().getOrDefault(category, 0);
            }, category -> NaturalSpawner.globalLimitForCategory(level, category, chunks)));
        }
        return;
    }

    /*
     * Enabled aggressive block sorting
     */
    private void printPlayerMobcaps(CommandSender sender, String[] args) {
        Player player;
        if (args.length == 0) {
            Player pl;
            if (!(sender instanceof Player)) {
                sender.sendMessage(Component.text("Must specify a player! ex: '/paper playermobcount playerName'", (TextColor)NamedTextColor.RED));
                return;
            }
            player = pl = (Player)sender;
        } else {
            if (args.length != 1) {
                sender.sendMessage(Component.text("Too many arguments!", (TextColor)NamedTextColor.RED));
                return;
            }
            String input = args[0];
            player = Bukkit.getPlayerExact(input);
            if (player == null) {
                sender.sendMessage(Component.text("Could not find player named '" + input + "'", (TextColor)NamedTextColor.RED));
                return;
            }
        }
        ServerPlayer serverPlayer = ((CraftPlayer)player).getHandle();
        ServerLevel level = serverPlayer.level();
        if (!level.paperConfig().entities.spawning.perPlayerMobSpawns) {
            sender.sendMessage(Component.text("Use '/paper mobcaps' for worlds where per-player mob spawning is disabled.", (TextColor)NamedTextColor.RED));
            return;
        }
        sender.sendMessage(Component.join(JoinConfiguration.noSeparators(), Component.text("Mobcaps for player: "), Component.text(player.getName(), (TextColor)NamedTextColor.GREEN)));
        sender.sendMessage(MobcapsCommand.createMobcapsComponent(category -> level.chunkSource.chunkMap.getMobCountNear(serverPlayer, (MobCategory)category), category -> level.getWorld().getSpawnLimitUnsafe(CraftSpawnCategory.toBukkit(category))));
    }

    private static Component createMobcapsComponent(ToIntFunction<MobCategory> countGetter, ToIntFunction<MobCategory> limitGetter) {
        return MOB_CATEGORY_COLORS.entrySet().stream().map(entry -> {
            MobCategory category = (MobCategory)entry.getKey();
            TextColor color = (TextColor)entry.getValue();
            Component categoryHover = Component.join(JoinConfiguration.noSeparators(), Component.text("Entity types in category ", TextColor.color(0xE0E0E0)), Component.text(category.getName(), color), Component.text(':', (TextColor)NamedTextColor.GRAY), Component.newline(), Component.newline(), BuiltInRegistries.ENTITY_TYPE.entrySet().stream().filter(it -> ((EntityType)it.getValue()).getCategory() == category).map(it -> Component.translatable(((EntityType)it.getValue()).getDescriptionId())).collect(Component.toComponent(Component.text(", ", (TextColor)NamedTextColor.GRAY))));
            Object categoryComponent = ((TextComponent.Builder)((TextComponent.Builder)Component.text().content("  " + category.getName()).color(color)).hoverEvent((HoverEventSource)categoryHover)).build();
            TextComponent.Builder builder = (TextComponent.Builder)Component.text().append(new Component[]{categoryComponent, Component.text(": ", (TextColor)NamedTextColor.GRAY)});
            int limit = limitGetter.applyAsInt(category);
            if (limit != -1) {
                builder.append(Component.text(countGetter.applyAsInt(category)), Component.text("/", (TextColor)NamedTextColor.GRAY), Component.text(limit));
            } else {
                builder.append((ComponentBuilder<?, ?>)((TextComponent.Builder)Component.text().append(Component.text('n'), Component.text("/", (TextColor)NamedTextColor.GRAY), Component.text('a'))).hoverEvent((HoverEventSource)Component.text("This category does not naturally spawn.")));
            }
            return builder;
        }).map(ComponentLike::asComponent).collect(Component.toComponent(Component.newline()));
    }
}

