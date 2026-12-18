// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.subcommands;

import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.ComponentBuilder;
import java.io.File;
import com.google.gson.JsonElement;
import ca.spottedleaf.moonrise.common.util.JsonUtil;
import net.minecraft.server.MinecraftServer;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import java.util.Locale;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.server.level.ServerLevel;
import net.kyori.adventure.text.TextComponent;
import net.minecraft.world.level.chunk.LevelChunk;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import org.bukkit.craftbukkit.CraftWorld;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import java.util.Iterator;
import java.util.Collections;
import java.util.Collection;
import org.bukkit.World;
import org.bukkit.Bukkit;
import java.util.ArrayList;
import io.papermc.paper.command.CommandUtil;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import io.papermc.paper.command.PaperSubcommand;

@DefaultQualifier(NonNull.class)
public final class ChunkDebugCommand implements PaperSubcommand
{
    @Override
    public boolean execute(final CommandSender sender, final String subCommand, final String[] args) {
        switch (subCommand) {
            case "debug": {
                this.doDebug(sender, args);
                break;
            }
            case "chunkinfo": {
                this.doChunkInfo(sender, args);
                break;
            }
            case "holderinfo": {
                this.doHolderInfo(sender, args);
                break;
            }
        }
        return true;
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String subCommand, final String[] args) {
        switch (subCommand) {
            case "debug": {
                if (args.length == 1) {
                    return CommandUtil.getListMatchingLast(sender, args, "help", "chunks");
                }
                break;
            }
            case "holderinfo": {
                final List<String> worldNames = new ArrayList<String>();
                worldNames.add("*");
                for (final World world : Bukkit.getWorlds()) {
                    worldNames.add(world.getName());
                }
                if (args.length == 1) {
                    return CommandUtil.getListMatchingLast(sender, args, worldNames);
                }
                break;
            }
            case "chunkinfo": {
                final List<String> worldNames = new ArrayList<String>();
                worldNames.add("*");
                for (final World world : Bukkit.getWorlds()) {
                    worldNames.add(world.getName());
                }
                if (args.length == 1) {
                    return CommandUtil.getListMatchingLast(sender, args, worldNames);
                }
                break;
            }
        }
        return Collections.emptyList();
    }
    
    private void doChunkInfo(final CommandSender sender, final String[] args) {
        List<World> worlds;
        if (args.length < 1 || args[0].equals("*")) {
            worlds = Bukkit.getWorlds();
        }
        else {
            worlds = new ArrayList<World>(args.length);
            for (String arg : args) {
                final World world = Bukkit.getWorld(arg);
                if (world == null) {
                    sender.sendMessage(Component.text("World '" + arg + "' is invalid", (TextColor)NamedTextColor.RED));
                    return;
                }
                worlds.add(world);
            }
        }
        int accumulatedTotal = 0;
        int accumulatedInactive = 0;
        int accumulatedBorder = 0;
        int accumulatedTicking = 0;
        int accumulatedEntityTicking = 0;
        for (final World bukkitWorld : worlds) {
            final ServerLevel world2 = ((CraftWorld)bukkitWorld).getHandle();
            int total = 0;
            int inactive = 0;
            int full = 0;
            int blockTicking = 0;
            int entityTicking = 0;
            for (final NewChunkHolder holder : world2.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolders()) {
                final NewChunkHolder.ChunkCompletion completion = holder.getLastChunkCompletion();
                final ChunkAccess chunk = (completion == null) ? null : completion.chunk();
                if (chunk instanceof final LevelChunk fullChunk) {
                    ++total;
                    switch (holder.getChunkStatus()) {
                        case INACCESSIBLE: {
                            ++inactive;
                            continue;
                        }
                        case FULL: {
                            ++full;
                            continue;
                        }
                        case BLOCK_TICKING: {
                            ++blockTicking;
                            continue;
                        }
                        case ENTITY_TICKING: {
                            ++entityTicking;
                            continue;
                        }
                    }
                }
            }
            accumulatedTotal += total;
            accumulatedInactive += inactive;
            accumulatedBorder += full;
            accumulatedTicking += blockTicking;
            accumulatedEntityTicking += entityTicking;
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)Component.text()).append(Component.text("Chunks in ", NamedTextColor.BLUE), Component.text(bukkitWorld.getName(), NamedTextColor.GREEN), Component.text(":")));
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", NamedTextColor.BLUE), Component.text(total), Component.text(" Inactive: ", NamedTextColor.BLUE), Component.text(inactive), Component.text(" Full: ", NamedTextColor.BLUE), Component.text(full), Component.text(" Block Ticking: ", NamedTextColor.BLUE), Component.text(blockTicking), Component.text(" Entity Ticking: ", NamedTextColor.BLUE), Component.text(entityTicking)));
        }
        if (worlds.size() > 1) {
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)Component.text()).append(Component.text("Chunks in ", NamedTextColor.BLUE), Component.text("all listed worlds", NamedTextColor.GREEN), Component.text(":", NamedTextColor.DARK_AQUA)));
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", NamedTextColor.BLUE), Component.text(accumulatedTotal), Component.text(" Inactive: ", NamedTextColor.BLUE), Component.text(accumulatedInactive), Component.text(" Full: ", NamedTextColor.BLUE), Component.text(accumulatedBorder), Component.text(" Block Ticking: ", NamedTextColor.BLUE), Component.text(accumulatedTicking), Component.text(" Entity Ticking: ", NamedTextColor.BLUE), Component.text(accumulatedEntityTicking)));
        }
    }
    
    private void doHolderInfo(final CommandSender sender, final String[] args) {
        List<World> worlds;
        if (args.length < 1 || args[0].equals("*")) {
            worlds = Bukkit.getWorlds();
        }
        else {
            worlds = new ArrayList<World>(args.length);
            for (String arg : args) {
                final World world = Bukkit.getWorld(arg);
                if (world == null) {
                    sender.sendMessage(Component.text("World '" + arg + "' is invalid", (TextColor)NamedTextColor.RED));
                    return;
                }
                worlds.add(world);
            }
        }
        int accumulatedTotal = 0;
        int accumulatedCanUnload = 0;
        int accumulatedNull = 0;
        int accumulatedReadOnly = 0;
        int accumulatedProtoChunk = 0;
        int accumulatedFullChunk = 0;
        for (final World bukkitWorld : worlds) {
            final ServerLevel world2 = ((CraftWorld)bukkitWorld).getHandle();
            int total = 0;
            int canUnload = 0;
            int nullChunks = 0;
            int readOnly = 0;
            int protoChunk = 0;
            int fullChunk = 0;
            for (final NewChunkHolder holder : world2.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolders()) {
                final NewChunkHolder.ChunkCompletion completion = holder.getLastChunkCompletion();
                final ChunkAccess chunk = (completion == null) ? null : completion.chunk();
                ++total;
                if (chunk == null) {
                    ++nullChunks;
                }
                else if (chunk instanceof ImposterProtoChunk) {
                    ++readOnly;
                }
                else if (chunk instanceof ProtoChunk) {
                    ++protoChunk;
                }
                else if (chunk instanceof LevelChunk) {
                    ++fullChunk;
                }
                if (holder.isSafeToUnload() == null) {
                    ++canUnload;
                }
            }
            accumulatedTotal += total;
            accumulatedCanUnload += canUnload;
            accumulatedNull += nullChunks;
            accumulatedReadOnly += readOnly;
            accumulatedProtoChunk += protoChunk;
            accumulatedFullChunk += fullChunk;
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)Component.text()).append(Component.text("Chunks in ", NamedTextColor.BLUE), Component.text(bukkitWorld.getName(), NamedTextColor.GREEN), Component.text(":")));
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", NamedTextColor.BLUE), Component.text(total), Component.text(" Unloadable: ", NamedTextColor.BLUE), Component.text(canUnload), Component.text(" Null: ", NamedTextColor.BLUE), Component.text(nullChunks), Component.text(" ReadOnly: ", NamedTextColor.BLUE), Component.text(readOnly), Component.text(" Proto: ", NamedTextColor.BLUE), Component.text(protoChunk), Component.text(" Full: ", NamedTextColor.BLUE), Component.text(fullChunk)));
        }
        if (worlds.size() > 1) {
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)Component.text()).append(Component.text("Chunks in ", NamedTextColor.BLUE), Component.text("all listed worlds", NamedTextColor.GREEN), Component.text(":", NamedTextColor.DARK_AQUA)));
            sender.sendMessage(((ComponentBuilder<C, ComponentLike>)((ComponentBuilder<C, TextComponent.Builder>)Component.text()).color((TextColor)NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", NamedTextColor.BLUE), Component.text(accumulatedTotal), Component.text(" Unloadable: ", NamedTextColor.BLUE), Component.text(accumulatedCanUnload), Component.text(" Null: ", NamedTextColor.BLUE), Component.text(accumulatedNull), Component.text(" ReadOnly: ", NamedTextColor.BLUE), Component.text(accumulatedReadOnly), Component.text(" Proto: ", NamedTextColor.BLUE), Component.text(accumulatedProtoChunk), Component.text(" Full: ", NamedTextColor.BLUE), Component.text(accumulatedFullChunk)));
        }
    }
    
    private void doDebug(final CommandSender sender, final String[] args) {
        if (args.length < 1) {
            sender.sendMessage(Component.text("Use /paper debug [chunks] help for more information on a specific command", NamedTextColor.RED));
            return;
        }
        final String lowerCase;
        final String debugType = lowerCase = args[0].toLowerCase(Locale.ROOT);
        switch (lowerCase) {
            case "chunks": {
                if (args.length >= 2 && args[1].toLowerCase(Locale.ROOT).equals("help")) {
                    sender.sendMessage(Component.text("Use /paper debug chunks to dump loaded chunk information to a file", NamedTextColor.RED));
                    break;
                }
                final File file = ChunkTaskScheduler.getChunkDebugFile();
                sender.sendMessage(Component.text("Writing chunk information dump to " + String.valueOf(file), (TextColor)NamedTextColor.GREEN));
                try {
                    JsonUtil.writeJson(ChunkTaskScheduler.debugAllWorlds(MinecraftServer.getServer()), file);
                    sender.sendMessage(Component.text("Successfully written chunk information!", NamedTextColor.GREEN));
                }
                catch (final Throwable thr) {
                    MinecraftServer.LOGGER.warn("Failed to dump chunk information to file " + file.toString(), thr);
                    sender.sendMessage(Component.text("Failed to dump chunk information, see console", NamedTextColor.RED));
                }
                break;
            }
            default: {
                sender.sendMessage(Component.text("Use /paper debug [chunks] help for more information on a specific command", NamedTextColor.RED));
                break;
            }
        }
    }
}
