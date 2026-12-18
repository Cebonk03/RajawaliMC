/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command.subcommands;

import ca.spottedleaf.moonrise.common.util.JsonUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.CraftWorld;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class ChunkDebugCommand
implements PaperSubcommand {
    private static transient /* synthetic */ String jqtyUBmTch = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean execute(CommandSender sender, String subCommand, String[] args) {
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
            }
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String subCommand, String[] args) {
        switch (subCommand) {
            case "debug": {
                if (args.length != 1) break;
                return CommandUtil.getListMatchingLast(sender, args, "help", "chunks");
            }
            case "holderinfo": {
                ArrayList<String> worldNames = new ArrayList<String>();
                worldNames.add("*");
                for (World world : Bukkit.getWorlds()) {
                    worldNames.add(world.getName());
                }
                if (args.length != 1) break;
                return CommandUtil.getListMatchingLast(sender, args, worldNames);
            }
            case "chunkinfo": {
                ArrayList<String> worldNames = new ArrayList<String>();
                worldNames.add("*");
                for (World world : Bukkit.getWorlds()) {
                    worldNames.add(world.getName());
                }
                if (args.length != 1) break;
                return CommandUtil.getListMatchingLast(sender, args, worldNames);
            }
        }
        return Collections.emptyList();
    }

    private void doChunkInfo(CommandSender sender, String[] args) {
        List<World> worlds;
        if (args.length < 1 || args[0].equals("*")) {
            worlds = Bukkit.getWorlds();
        } else {
            worlds = new ArrayList<World>(args.length);
            for (String arg : args) {
                @Nullable World world = Bukkit.getWorld(arg);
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
        for (World bukkitWorld : worlds) {
            ServerLevel world = ((CraftWorld)bukkitWorld).getHandle();
            int total = 0;
            int inactive = 0;
            int full = 0;
            int blockTicking = 0;
            int entityTicking = 0;
            for (NewChunkHolder holder : world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolders()) {
                NewChunkHolder.ChunkCompletion completion = holder.getLastChunkCompletion();
                ChunkAccess chunk = completion == null ? null : completion.chunk();
                if (!(chunk instanceof LevelChunk)) continue;
                LevelChunk fullChunk = (LevelChunk)chunk;
                ++total;
                switch (holder.getChunkStatus()) {
                    case INACCESSIBLE: {
                        ++inactive;
                        break;
                    }
                    case FULL: {
                        ++full;
                        break;
                    }
                    case BLOCK_TICKING: {
                        ++blockTicking;
                        break;
                    }
                    case ENTITY_TICKING: {
                        ++entityTicking;
                    }
                }
            }
            accumulatedTotal += total;
            accumulatedInactive += inactive;
            accumulatedBorder += full;
            accumulatedTicking += blockTicking;
            accumulatedEntityTicking += entityTicking;
            sender.sendMessage((ComponentLike)Component.text().append(Component.text("Chunks in ", (TextColor)NamedTextColor.BLUE), Component.text(bukkitWorld.getName(), (TextColor)NamedTextColor.GREEN), Component.text(":")));
            sender.sendMessage((ComponentLike)((TextComponent.Builder)Component.text().color(NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", (TextColor)NamedTextColor.BLUE), Component.text(total), Component.text(" Inactive: ", (TextColor)NamedTextColor.BLUE), Component.text(inactive), Component.text(" Full: ", (TextColor)NamedTextColor.BLUE), Component.text(full), Component.text(" Block Ticking: ", (TextColor)NamedTextColor.BLUE), Component.text(blockTicking), Component.text(" Entity Ticking: ", (TextColor)NamedTextColor.BLUE), Component.text(entityTicking)));
        }
        if (worlds.size() > 1) {
            sender.sendMessage((ComponentLike)Component.text().append(Component.text("Chunks in ", (TextColor)NamedTextColor.BLUE), Component.text("all listed worlds", (TextColor)NamedTextColor.GREEN), Component.text(":", (TextColor)NamedTextColor.DARK_AQUA)));
            sender.sendMessage((ComponentLike)((TextComponent.Builder)Component.text().color(NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedTotal), Component.text(" Inactive: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedInactive), Component.text(" Full: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedBorder), Component.text(" Block Ticking: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedTicking), Component.text(" Entity Ticking: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedEntityTicking)));
        }
    }

    private void doHolderInfo(CommandSender sender, String[] args) {
        List<World> worlds;
        if (args.length < 1 || args[0].equals("*")) {
            worlds = Bukkit.getWorlds();
        } else {
            worlds = new ArrayList<World>(args.length);
            for (String arg : args) {
                @Nullable World world = Bukkit.getWorld(arg);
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
        for (World bukkitWorld : worlds) {
            ServerLevel world = ((CraftWorld)bukkitWorld).getHandle();
            int total = 0;
            int canUnload = 0;
            int nullChunks = 0;
            int readOnly = 0;
            int protoChunk = 0;
            int fullChunk = 0;
            for (NewChunkHolder holder : world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolders()) {
                NewChunkHolder.ChunkCompletion completion = holder.getLastChunkCompletion();
                ChunkAccess chunk = completion == null ? null : completion.chunk();
                ++total;
                if (chunk == null) {
                    ++nullChunks;
                } else if (chunk instanceof ImposterProtoChunk) {
                    ++readOnly;
                } else if (chunk instanceof ProtoChunk) {
                    ++protoChunk;
                } else if (chunk instanceof LevelChunk) {
                    ++fullChunk;
                }
                if (holder.isSafeToUnload() != null) continue;
                ++canUnload;
            }
            accumulatedTotal += total;
            accumulatedCanUnload += canUnload;
            accumulatedNull += nullChunks;
            accumulatedReadOnly += readOnly;
            accumulatedProtoChunk += protoChunk;
            accumulatedFullChunk += fullChunk;
            sender.sendMessage((ComponentLike)Component.text().append(Component.text("Chunks in ", (TextColor)NamedTextColor.BLUE), Component.text(bukkitWorld.getName(), (TextColor)NamedTextColor.GREEN), Component.text(":")));
            sender.sendMessage((ComponentLike)((TextComponent.Builder)Component.text().color(NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", (TextColor)NamedTextColor.BLUE), Component.text(total), Component.text(" Unloadable: ", (TextColor)NamedTextColor.BLUE), Component.text(canUnload), Component.text(" Null: ", (TextColor)NamedTextColor.BLUE), Component.text(nullChunks), Component.text(" ReadOnly: ", (TextColor)NamedTextColor.BLUE), Component.text(readOnly), Component.text(" Proto: ", (TextColor)NamedTextColor.BLUE), Component.text(protoChunk), Component.text(" Full: ", (TextColor)NamedTextColor.BLUE), Component.text(fullChunk)));
        }
        if (worlds.size() > 1) {
            sender.sendMessage((ComponentLike)Component.text().append(Component.text("Chunks in ", (TextColor)NamedTextColor.BLUE), Component.text("all listed worlds", (TextColor)NamedTextColor.GREEN), Component.text(":", (TextColor)NamedTextColor.DARK_AQUA)));
            sender.sendMessage((ComponentLike)((TextComponent.Builder)Component.text().color(NamedTextColor.DARK_AQUA)).append(Component.text("Total: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedTotal), Component.text(" Unloadable: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedCanUnload), Component.text(" Null: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedNull), Component.text(" ReadOnly: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedReadOnly), Component.text(" Proto: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedProtoChunk), Component.text(" Full: ", (TextColor)NamedTextColor.BLUE), Component.text(accumulatedFullChunk)));
        }
    }

    private void doDebug(CommandSender sender, String[] args) {
        String debugType;
        if (args.length < 1) {
            sender.sendMessage(Component.text("Use /paper debug [chunks] help for more information on a specific command", (TextColor)NamedTextColor.RED));
            return;
        }
        switch (debugType = args[0].toLowerCase(Locale.ROOT)) {
            case "chunks": {
                if (args.length >= 2 && args[1].toLowerCase(Locale.ROOT).equals("help")) {
                    sender.sendMessage(Component.text("Use /paper debug chunks to dump loaded chunk information to a file", (TextColor)NamedTextColor.RED));
                    break;
                }
                File file = ChunkTaskScheduler.getChunkDebugFile();
                sender.sendMessage(Component.text("Writing chunk information dump to " + String.valueOf(file), (TextColor)NamedTextColor.GREEN));
                try {
                    JsonUtil.writeJson(ChunkTaskScheduler.debugAllWorlds(MinecraftServer.getServer()), file);
                    sender.sendMessage(Component.text("Successfully written chunk information!", (TextColor)NamedTextColor.GREEN));
                }
                catch (Throwable thr) {
                    MinecraftServer.LOGGER.warn("Failed to dump chunk information to file " + file.toString(), thr);
                    sender.sendMessage(Component.text("Failed to dump chunk information, see console", (TextColor)NamedTextColor.RED));
                }
                break;
            }
            default: {
                sender.sendMessage(Component.text("Use /paper debug [chunks] help for more information on a specific command", (TextColor)NamedTextColor.RED));
            }
        }
    }
}

