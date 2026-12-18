// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.world.level.biome.Climate;
import java.util.Optional;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.core.SectionPos;
import java.util.ArrayList;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import java.util.function.Supplier;
import java.util.function.Consumer;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.apache.commons.lang3.mutable.MutableInt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.commands.arguments.ResourceOrTagArgument;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.registries.Registries;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class FillBiomeCommand
{
    public static final SimpleCommandExceptionType ERROR_NOT_LOADED;
    private static final Dynamic2CommandExceptionType ERROR_VOLUME_TOO_LARGE;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("fillbiome").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("from", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("to", (ArgumentType<Object>)BlockPosArgument.blockPos()).then(Commands.argument("biome", (ArgumentType<Object>)ResourceArgument.resource(context, (ResourceKey<? extends Registry<Object>>)Registries.BIOME)).executes(context1 -> fill(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "from"), BlockPosArgument.getLoadedBlockPos(context1, "to"), ResourceArgument.getResource(context1, "biome", Registries.BIOME), holder -> 1)).then(Commands.literal("replace").then(Commands.argument("filter", (ArgumentType<Object>)ResourceOrTagArgument.resourceOrTag(context, (ResourceKey<? extends Registry<Object>>)Registries.BIOME)).executes(context1 -> fill(context1.getSource(), BlockPosArgument.getLoadedBlockPos(context1, "from"), BlockPosArgument.getLoadedBlockPos(context1, "to"), ResourceArgument.getResource(context1, "biome", Registries.BIOME), ResourceOrTagArgument.getResourceOrTag(context1, "filter", Registries.BIOME)))))))));
    }
    
    private static int quantize(final int value) {
        return QuartPos.toBlock(QuartPos.fromBlock(value));
    }
    
    private static BlockPos quantize(final BlockPos pos) {
        return new BlockPos(quantize(pos.getX()), quantize(pos.getY()), quantize(pos.getZ()));
    }
    
    private static BiomeResolver makeResolver(final MutableInt biomeEntries, final ChunkAccess chunk, final BoundingBox targetRegion, final Holder<Biome> replacementBiome, final Predicate<Holder<Biome>> filter) {
        return (x, y, z, sampler) -> {
            final int blockPosX = QuartPos.toBlock(x);
            final int blockPosY = QuartPos.toBlock(y);
            final int blockPosZ = QuartPos.toBlock(z);
            final Holder<Biome> noiseBiome = chunk.getNoiseBiome(x, y, z);
            if (targetRegion.isInside(blockPosX, blockPosY, blockPosZ) && filter.test(noiseBiome)) {
                biomeEntries.increment();
                return replacementBiome;
            }
            else {
                return noiseBiome;
            }
        };
    }
    
    public static Either<Integer, CommandSyntaxException> fill(final ServerLevel level, final BlockPos from, final BlockPos to, final Holder<Biome> biome) {
        return fill(level, from, to, biome, holder -> true, supplier -> {});
    }
    
    public static Either<Integer, CommandSyntaxException> fill(final ServerLevel level, final BlockPos from, final BlockPos to, final Holder<Biome> biome, final Predicate<Holder<Biome>> filter, final Consumer<Supplier<Component>> messageOutput) {
        final BlockPos blockPos = quantize(from);
        final BlockPos blockPos2 = quantize(to);
        final BoundingBox boundingBox = BoundingBox.fromCorners(blockPos, blockPos2);
        final int i = boundingBox.getXSpan() * boundingBox.getYSpan() * boundingBox.getZSpan();
        final int i2 = level.getGameRules().get(GameRules.MAX_BLOCK_MODIFICATIONS);
        if (i > i2) {
            return Either.right(FillBiomeCommand.ERROR_VOLUME_TOO_LARGE.create(i2, i));
        }
        final List<ChunkAccess> list = new ArrayList<ChunkAccess>();
        for (int sectionPosMinZ = SectionPos.blockToSectionCoord(boundingBox.minZ()); sectionPosMinZ <= SectionPos.blockToSectionCoord(boundingBox.maxZ()); ++sectionPosMinZ) {
            for (int sectionPosMinX = SectionPos.blockToSectionCoord(boundingBox.minX()); sectionPosMinX <= SectionPos.blockToSectionCoord(boundingBox.maxX()); ++sectionPosMinX) {
                final ChunkAccess chunk = level.getChunk(sectionPosMinX, sectionPosMinZ, ChunkStatus.FULL, false);
                if (chunk == null) {
                    return Either.right(FillBiomeCommand.ERROR_NOT_LOADED.create());
                }
                list.add(chunk);
            }
        }
        final MutableInt mutableInt = new MutableInt(0);
        final Iterator<ChunkAccess> iterator = list.iterator();
        while (iterator.hasNext()) {
            final ChunkAccess chunk = iterator.next();
            chunk.fillBiomesFromNoise(makeResolver(mutableInt, chunk, boundingBox, biome, filter), level.getChunkSource().randomState().sampler());
            chunk.markUnsaved();
        }
        level.getChunkSource().chunkMap.resendBiomesForChunks(list);
        messageOutput.accept(() -> Component.translatable("commands.fillbiome.success.count", mutableInt.intValue(), boundingBox.minX(), boundingBox.minY(), boundingBox.minZ(), boundingBox.maxX(), boundingBox.maxY(), boundingBox.maxZ()));
        return Either.left(mutableInt.intValue());
    }
    
    private static int fill(final CommandSourceStack source, final BlockPos from, final BlockPos to, final Holder.Reference<Biome> biome, final Predicate<Holder<Biome>> filter) throws CommandSyntaxException {
        final Either<Integer, CommandSyntaxException> either = fill(source.getLevel(), from, to, biome, filter, supplier -> source.sendSuccess(supplier, true));
        final Optional<CommandSyntaxException> optional = either.right();
        if (optional.isPresent()) {
            throw optional.get();
        }
        return either.left().get();
    }
    
    static {
        ERROR_NOT_LOADED = new SimpleCommandExceptionType(Component.translatable("argument.pos.unloaded"));
        ERROR_VOLUME_TOO_LARGE = new Dynamic2CommandExceptionType((maxBlocks, specifiedBlocks) -> Component.translatableEscape("commands.fillbiome.toobig", maxBlocks, specifiedBlocks));
    }
}
