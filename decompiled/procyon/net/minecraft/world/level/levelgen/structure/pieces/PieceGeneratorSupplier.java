// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.pieces;

import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.function.Predicate;
import java.util.Optional;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

@FunctionalInterface
public interface PieceGeneratorSupplier<C extends FeatureConfiguration>
{
    Optional<PieceGenerator<C>> createGenerator(final Context<C> p0);
    
    default <C extends FeatureConfiguration> PieceGeneratorSupplier<C> simple(final Predicate<Context<C>> predicate, final PieceGenerator<C> pieceGenerator) {
        final Optional<PieceGenerator<C>> optional = Optional.of(pieceGenerator);
        return context -> predicate.test(context) ? optional : Optional.empty();
    }
    
    default <C extends FeatureConfiguration> Predicate<Context<C>> checkForBiomeOnTop(final Heightmap.Types heightmapType) {
        return context -> context.validBiomeOnTop(heightmapType);
    }
    
    record Context<C extends FeatureConfiguration>(ChunkGenerator chunkGenerator, BiomeSource biomeSource, RandomState randomState, long seed, ChunkPos chunkPos, C config, LevelHeightAccessor heightAccessor, Predicate<Holder<Biome>> validBiome, StructureTemplateManager structureTemplateManager, RegistryAccess registryAccess) {
        public boolean validBiomeOnTop(final Heightmap.Types heightmapType) {
            final int middleBlockX = this.chunkPos.getMiddleBlockX();
            final int middleBlockZ = this.chunkPos.getMiddleBlockZ();
            final int firstOccupiedHeight = this.chunkGenerator.getFirstOccupiedHeight(middleBlockX, middleBlockZ, heightmapType, this.heightAccessor, this.randomState);
            final Holder<Biome> noiseBiome = this.chunkGenerator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(middleBlockX), QuartPos.fromBlock(firstOccupiedHeight), QuartPos.fromBlock(middleBlockZ), this.randomState.sampler());
            return this.validBiome.test(noiseBiome);
        }
    }
}
