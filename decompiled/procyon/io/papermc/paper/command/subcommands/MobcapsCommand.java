// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import com.google.common.collect.ImmutableMap;
import net.kyori.adventure.text.TranslatableComponent;
import net.kyori.adventure.text.event.HoverEventSource;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.ComponentBuilder;
import java.util.stream.Collector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.ToIntFunction;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.craftbukkit.util.CraftSpawnCategory;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.JoinConfiguration;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.World;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.Iterator;
import org.bukkit.entity.Player;
import java.util.Collections;
import java.util.ArrayList;
import java.util.function.Function;
import org.bukkit.generator.WorldInfo;
import org.bukkit.Bukkit;
import java.util.Collection;
import io.papermc.paper.command.CommandUtil;
import java.util.List;
import org.bukkit.command.CommandSender;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.world.entity.MobCategory;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class MobcapsCommand implements PaperSubcommand
{
    static final Map<MobCategory, TextColor> MOB_CATEGORY_COLORS;
    
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        switch (subCommand) {
            case "mobcaps": {
                this.printMobcaps(sender, args);
                break;
            }
            case "playermobcaps": {
                this.printPlayerMobcaps(sender, args);
                break;
            }
        }
        return true;
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        return switch (subCommand) {
            case "mobcaps" -> CommandUtil.getListMatchingLast(sender, args, this.suggestMobcaps(args));
            case "playermobcaps" -> CommandUtil.getListMatchingLast(sender, args, this.suggestPlayerMobcaps(sender, args));
            default -> throw new IllegalArgumentException();
        };
    }
    
    private List<String> suggestMobcaps(final String[] args) {
        if (args.length == 1) {
            final List<String> worlds = new ArrayList<String>((Collection<? extends String>)Bukkit.getWorlds().stream().map((Function<? super Object, ?>)WorldInfo::getName).toList());
            worlds.add("*");
            return worlds;
        }
        return Collections.emptyList();
    }
    
    private List<String> suggestPlayerMobcaps(final CommandSender sender, final String[] args) {
        if (args.length == 1) {
            final List<String> list = new ArrayList<String>();
            for (final Player player : Bukkit.getOnlinePlayers()) {
                if (sender instanceof final Player senderPlayer) {
                    if (!senderPlayer.canSee(player)) {
                        continue;
                    }
                }
                list.add(player.getName());
            }
            return list;
        }
        return Collections.emptyList();
    }
    
    private void printMobcaps(final CommandSender sender, final String[] args) {
        List<World> worlds;
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Component.text("Must specify a world! ex: '/paper mobcaps world'", NamedTextColor.RED));
                return;
            }
            final Player player = (Player)sender;
            worlds = List.of(player.getWorld());
        }
        else {
            if (args.length != 1) {
                sender.sendMessage(Component.text("Too many arguments!", NamedTextColor.RED));
                return;
            }
            final String input = args[0];
            if (input.equals("*")) {
                worlds = Bukkit.getWorlds();
            }
            else {
                final World world = Bukkit.getWorld(input);
                if (world == null) {
                    sender.sendMessage(Component.text("'" + input + "' is not a valid world!", (TextColor)NamedTextColor.RED));
                    return;
                }
                worlds = List.of(world);
            }
        }
        final Iterator<World> iterator = worlds.iterator();
        while (iterator.hasNext()) {
            final World world = iterator.next();
            final ServerLevel level = ((CraftWorld)world).getHandle();
            final NaturalSpawner.SpawnState state = level.getChunkSource().getLastSpawnState();
            int chunks;
            if (state == null) {
                chunks = 0;
            }
            else {
                chunks = state.getSpawnableChunkCount();
            }
            sender.sendMessage(Component.join(JoinConfiguration.noSeparators(), Component.text("Mobcaps for world: "), Component.text(world.getName(), NamedTextColor.AQUA), Component.text(" (" + chunks + " spawnable chunks)")));
            sender.sendMessage(createMobcapsComponent(category -> {
                if (state == null) {
                    return 0;
                }
                else {
                    return state.getMobCategoryCounts().getOrDefault(category, 0);
                }
            }, category -> NaturalSpawner.globalLimitForCategory(level, category, chunks)));
        }
    }
    
    private void printPlayerMobcaps(final CommandSender sender, final String[] args) {
        Player player;
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(Component.text("Must specify a player! ex: '/paper playermobcount playerName'", NamedTextColor.RED));
                return;
            }
            final Player pl = player = (Player)sender;
        }
        else {
            if (args.length != 1) {
                sender.sendMessage(Component.text("Too many arguments!", NamedTextColor.RED));
                return;
            }
            final String input = args[0];
            player = Bukkit.getPlayerExact(input);
            if (player == null) {
                sender.sendMessage(Component.text("Could not find player named '" + input, (TextColor)NamedTextColor.RED));
                return;
            }
        }
        final ServerPlayer serverPlayer = ((CraftPlayer)player).getHandle();
        final ServerLevel level = serverPlayer.level();
        if (!level.paperConfig().entities.spawning.perPlayerMobSpawns) {
            sender.sendMessage(Component.text("Use '/paper mobcaps' for worlds where per-player mob spawning is disabled.", NamedTextColor.RED));
            return;
        }
        sender.sendMessage(Component.join(JoinConfiguration.noSeparators(), Component.text("Mobcaps for player: "), Component.text(player.getName(), NamedTextColor.GREEN)));
        sender.sendMessage(createMobcapsComponent(category -> level.chunkSource.chunkMap.getMobCountNear(serverPlayer, category), category -> level.getWorld().getSpawnLimitUnsafe(CraftSpawnCategory.toBukkit(category))));
    }
    
    private static Component createMobcapsComponent(final ToIntFunction<MobCategory> countGetter, final ToIntFunction<MobCategory> limitGetter) {
        return MobcapsCommand.MOB_CATEGORY_COLORS.entrySet().stream().map(entry -> {
            final MobCategory category = entry.getKey();
            final TextColor color = entry.getValue();
            final Component categoryHover = Component.join(JoinConfiguration.noSeparators(), Component.text("Entity types in category ", TextColor.color(14737632)), Component.text(category.getName(), color), Component.text(':', NamedTextColor.GRAY), Component.newline(), Component.newline(), BuiltInRegistries.ENTITY_TYPE.entrySet().stream().filter(it -> it.getValue().getCategory() == category).map(it -> Component.translatable(it.getValue().getDescriptionId())).collect((Collector<? super Object, ? extends ComponentBuilder<?, ?>, Component>)Component.toComponent(Component.text(", ", NamedTextColor.GRAY))));
            final Component categoryComponent = ((ComponentBuilder<Component, B>)((ComponentBuilder<C, TextComponent.Builder>)((ComponentBuilder<C, TextComponent.Builder>)Component.text().content("  " + category.getName())).color(color)).hoverEvent((HoverEventSource<?>)categoryHover)).build();
            final TextComponent.Builder builder = ((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(categoryComponent, Component.text(": ", NamedTextColor.GRAY));
            final int limit = limitGetter.applyAsInt(category);
            if (limit != -1) {
                builder.append(Component.text(countGetter.applyAsInt(category)), Component.text("/", NamedTextColor.GRAY), Component.text(limit));
            }
            else {
                builder.append(((ComponentBuilder<C, ComponentBuilder<?, ?>>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).append(Component.text('n'), Component.text("/", NamedTextColor.GRAY), Component.text('a'))).hoverEvent((HoverEventSource<?>)Component.text("This category does not naturally spawn.")));
            }
            return builder;
        }).map((Function<? super Object, ?>)ComponentLike::asComponent).collect((Collector<? super Object, ? extends ComponentBuilder<?, ?>, Component>)Component.toComponent(Component.newline()));
    }
    
    static {
        MOB_CATEGORY_COLORS = ImmutableMap.builder().put(MobCategory.MONSTER, NamedTextColor.RED).put(MobCategory.CREATURE, NamedTextColor.GREEN).put(MobCategory.AMBIENT, NamedTextColor.GRAY).put(MobCategory.AXOLOTLS, (NamedTextColor)TextColor.color(7546111)).put(MobCategory.UNDERGROUND_WATER_CREATURE, (NamedTextColor)TextColor.color(3490278)).put(MobCategory.WATER_CREATURE, (NamedTextColor)TextColor.color(28415)).put(MobCategory.WATER_AMBIENT, (NamedTextColor)TextColor.color(46079)).put(MobCategory.MISC, (NamedTextColor)TextColor.color(6513507)).build();
    }
}
