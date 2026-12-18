// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.core.SectionPos;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.function.Function;
import com.google.common.base.Joiner;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ColumnPos;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.ColumnPosArgument;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;

public class ForceLoadCommand
{
    private static final int MAX_CHUNK_LIMIT = 256;
    private static final Dynamic2CommandExceptionType ERROR_TOO_MANY_CHUNKS;
    private static final Dynamic2CommandExceptionType ERROR_NOT_TICKING;
    private static final SimpleCommandExceptionType ERROR_ALL_ADDED;
    private static final SimpleCommandExceptionType ERROR_NONE_REMOVED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("forceload").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("add").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("from", (ArgumentType<Object>)ColumnPosArgument.columnPos()).executes(commandContext -> changeForceLoad(commandContext.getSource(), ColumnPosArgument.getColumnPos(commandContext, "from"), ColumnPosArgument.getColumnPos(commandContext, "from"), true)).then(Commands.argument("to", (ArgumentType<Object>)ColumnPosArgument.columnPos()).executes(context -> changeForceLoad(context.getSource(), ColumnPosArgument.getColumnPos(context, "from"), ColumnPosArgument.getColumnPos(context, "to"), true))))).then(Commands.literal("remove").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("from", (ArgumentType<Object>)ColumnPosArgument.columnPos()).executes(context -> changeForceLoad(context.getSource(), ColumnPosArgument.getColumnPos(context, "from"), ColumnPosArgument.getColumnPos(context, "from"), false)).then(Commands.argument("to", (ArgumentType<Object>)ColumnPosArgument.columnPos()).executes(context -> changeForceLoad(context.getSource(), ColumnPosArgument.getColumnPos(context, "from"), ColumnPosArgument.getColumnPos(context, "to"), false)))).then(Commands.literal("all").executes(context -> removeAll(context.getSource())))).then(Commands.literal("query").executes(context -> listForceLoad(context.getSource())).then(Commands.argument("pos", (ArgumentType<Object>)ColumnPosArgument.columnPos()).executes(context -> queryForceLoad(context.getSource(), ColumnPosArgument.getColumnPos(context, "pos"))))));
    }
    
    private static int queryForceLoad(final CommandSourceStack source, final ColumnPos pos) throws CommandSyntaxException {
        final ChunkPos chunkPos = pos.toChunkPos();
        final ServerLevel level = source.getLevel();
        final ResourceKey<Level> resourceKey = level.dimension();
        final boolean flag = level.getForceLoadedChunks().contains(chunkPos.toLong());
        if (flag) {
            source.sendSuccess(() -> Component.translatable("commands.forceload.query.success", Component.translationArg(chunkPos), Component.translationArg(resourceKey.identifier())), false);
            return 1;
        }
        throw ForceLoadCommand.ERROR_NOT_TICKING.create(chunkPos, resourceKey.identifier());
    }
    
    private static int listForceLoad(final CommandSourceStack source) {
        final ServerLevel level = source.getLevel();
        final ResourceKey<Level> resourceKey = level.dimension();
        final LongSet forceLoadedChunks = level.getForceLoadedChunks();
        final int size = forceLoadedChunks.size();
        if (size > 0) {
            final String string = Joiner.on(", ").join(forceLoadedChunks.stream().sorted().map((Function<? super Long, ?>)ChunkPos::new).map((Function<? super Object, ?>)ChunkPos::toString).iterator());
            if (size == 1) {
                source.sendSuccess(() -> Component.translatable("commands.forceload.list.single", Component.translationArg(resourceKey.identifier()), string), false);
            }
            else {
                source.sendSuccess(() -> Component.translatable("commands.forceload.list.multiple", size, Component.translationArg(resourceKey.identifier()), string), false);
            }
        }
        else {
            source.sendFailure(Component.translatable("commands.forceload.added.none", Component.translationArg(resourceKey.identifier())));
        }
        return size;
    }
    
    private static int removeAll(final CommandSourceStack source) {
        final ServerLevel level = source.getLevel();
        final ResourceKey<Level> resourceKey = level.dimension();
        final LongSet forceLoadedChunks = level.getForceLoadedChunks();
        forceLoadedChunks.forEach(l -> level.setChunkForced(ChunkPos.getX(l), ChunkPos.getZ(l), false));
        source.sendSuccess(() -> Component.translatable("commands.forceload.removed.all", Component.translationArg(resourceKey.identifier())), true);
        return 0;
    }
    
    private static int changeForceLoad(final CommandSourceStack source, final ColumnPos from, final ColumnPos to, final boolean add) throws CommandSyntaxException {
        final int min = Math.min(from.x(), to.x());
        final int min2 = Math.min(from.z(), to.z());
        final int max = Math.max(from.x(), to.x());
        final int max2 = Math.max(from.z(), to.z());
        if (min < -30000000 || min2 < -30000000 || max >= 30000000 || max2 >= 30000000) {
            throw BlockPosArgument.ERROR_OUT_OF_WORLD.create();
        }
        final int sectionPosCoord = SectionPos.blockToSectionCoord(min);
        final int sectionPosCoord2 = SectionPos.blockToSectionCoord(min2);
        final int sectionPosCoord3 = SectionPos.blockToSectionCoord(max);
        final int sectionPosCoord4 = SectionPos.blockToSectionCoord(max2);
        final long l = (sectionPosCoord3 - sectionPosCoord + 1L) * (sectionPosCoord4 - sectionPosCoord2 + 1L);
        if (l > 256L) {
            throw ForceLoadCommand.ERROR_TOO_MANY_CHUNKS.create(256, l);
        }
        final ServerLevel level = source.getLevel();
        final ResourceKey<Level> resourceKey = level.dimension();
        ChunkPos chunkPos = null;
        int i = 0;
        for (int i2 = sectionPosCoord; i2 <= sectionPosCoord3; ++i2) {
            for (int i3 = sectionPosCoord2; i3 <= sectionPosCoord4; ++i3) {
                final boolean flag = level.setChunkForced(i2, i3, add);
                if (flag) {
                    ++i;
                    if (chunkPos == null) {
                        chunkPos = new ChunkPos(i2, i3);
                    }
                }
            }
        }
        final ChunkPos chunkPos2 = chunkPos;
        final int i2x = i;
        if (i2x == 0) {
            throw (add ? ForceLoadCommand.ERROR_ALL_ADDED : ForceLoadCommand.ERROR_NONE_REMOVED).create();
        }
        if (i2x == 1) {
            source.sendSuccess(() -> Component.translatable("commands.forceload." + (add ? "added" : "removed") + ".single", Component.translationArg(chunkPos1), Component.translationArg(resourceKey.identifier())), true);
        }
        else {
            final ChunkPos chunkPos3 = new ChunkPos(sectionPosCoord, sectionPosCoord2);
            final ChunkPos chunkPos4 = new ChunkPos(sectionPosCoord3, sectionPosCoord4);
            source.sendSuccess(() -> Component.translatable("commands.forceload." + (add ? "added" : "removed") + ".multiple", i2x, Component.translationArg(resourceKey.identifier()), Component.translationArg(chunkPos2), Component.translationArg(chunkPos3)), true);
        }
        return i2x;
    }
    
    static {
        ERROR_TOO_MANY_CHUNKS = new Dynamic2CommandExceptionType((maxChunks, specifiedChunks) -> Component.translatableEscape("commands.forceload.toobig", maxChunks, specifiedChunks));
        ERROR_NOT_TICKING = new Dynamic2CommandExceptionType((chunkPos, level) -> Component.translatableEscape("commands.forceload.query.failure", chunkPos, level));
        ERROR_ALL_ADDED = new SimpleCommandExceptionType(Component.translatable("commands.forceload.added.failure"));
        ERROR_NONE_REMOVED = new SimpleCommandExceptionType(Component.translatable("commands.forceload.removed.failure"));
    }
}
