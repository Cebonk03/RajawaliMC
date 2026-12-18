// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.NaturalSpawner;
import java.util.HashSet;
import net.minecraft.world.level.chunk.LevelChunkSection;
import com.google.common.collect.Sets;
import java.util.Iterator;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.chunk.CarvingMask;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.util.RandomSource;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import java.util.OptionalInt;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.level.NoiseColumn;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.BiomeResolver;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.block.Blocks;
import com.google.common.base.Suppliers;
import net.minecraft.world.level.biome.BiomeSource;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class NoiseBasedChunkGenerator extends ChunkGenerator
{
    public static final MapCodec<NoiseBasedChunkGenerator> CODEC;
    private static final BlockState AIR;
    public final Holder<NoiseGeneratorSettings> settings;
    public Supplier<Aquifer.FluidPicker> globalFluidPicker;
    
    public NoiseBasedChunkGenerator(final BiomeSource biomeSource, final Holder<NoiseGeneratorSettings> settings) {
        super(biomeSource);
        this.settings = settings;
        this.globalFluidPicker = Suppliers.memoize(() -> createFluidPicker(settings.value()));
    }
    
    private static Aquifer.FluidPicker createFluidPicker(final NoiseGeneratorSettings settings) {
        final Aquifer.FluidStatus fluidStatus = new Aquifer.FluidStatus(-54, Blocks.LAVA.defaultBlockState());
        final int seaLevel = settings.seaLevel();
        final Aquifer.FluidStatus fluidStatus2 = new Aquifer.FluidStatus(seaLevel, settings.defaultFluid());
        final Aquifer.FluidStatus fluidStatus3 = new Aquifer.FluidStatus(-4064, Blocks.AIR.defaultBlockState());
        return (x, y, z) -> {
            if (SharedConstants.DEBUG_DISABLE_FLUID_GENERATION) {
                return fluidStatus2;
            }
            else {
                return (y < Math.min(-54, seaLevel)) ? fluidStatus : fluidStatus1;
            }
        };
    }
    
    @Override
    public CompletableFuture<ChunkAccess> createBiomes(final RandomState randomState, final Blender blender, final StructureManager structureManager, final ChunkAccess chunk) {
        return CompletableFuture.supplyAsync(() -> {
            this.doCreateBiomes(blender, randomState, structureManager, chunk);
            return chunk;
        }, Runnable::run);
    }
    
    private void doCreateBiomes(final Blender blender, final RandomState random, final StructureManager structureManager, final ChunkAccess chunk) {
        final NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccess -> this.createNoiseChunk(chunkAccess, structureManager, blender, random));
        final BiomeResolver biomeResolver = BelowZeroRetrogen.getBiomeResolver(blender.getBiomeResolver(super.biomeSource), chunk);
        chunk.fillBiomesFromNoise(biomeResolver, noiseChunk.cachedClimateSampler(random.router(), this.settings.value().spawnTarget()));
    }
    
    private NoiseChunk createNoiseChunk(final ChunkAccess chunk, final StructureManager structureManager, final Blender blender, final RandomState random) {
        return NoiseChunk.forChunk(chunk, random, Beardifier.forStructuresInChunk(structureManager, chunk.getPos()), this.settings.value(), this.globalFluidPicker.get(), blender);
    }
    
    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return NoiseBasedChunkGenerator.CODEC;
    }
    
    public Holder<NoiseGeneratorSettings> generatorSettings() {
        return this.settings;
    }
    
    public boolean stable(final ResourceKey<NoiseGeneratorSettings> settings) {
        return this.settings.is(settings);
    }
    
    @Override
    public int getBaseHeight(final int x, final int z, final Heightmap.Types type, final LevelHeightAccessor level, final RandomState random) {
        return this.iterateNoiseColumn(level, random, x, z, null, type.isOpaque()).orElse(level.getMinY());
    }
    
    @Override
    public NoiseColumn getBaseColumn(final int x, final int z, final LevelHeightAccessor height, final RandomState random) {
        final MutableObject<NoiseColumn> mutableObject = new MutableObject<NoiseColumn>();
        this.iterateNoiseColumn(height, random, x, z, mutableObject, null);
        return mutableObject.get();
    }
    
    @Override
    public void addDebugScreenInfo(final List<String> info, final RandomState random, final BlockPos pos) {
        final DecimalFormat decimalFormat = new DecimalFormat("0.000", DecimalFormatSymbols.getInstance(Locale.ROOT));
        final NoiseRouter noiseRouter = random.router();
        final DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(pos.getX(), pos.getY(), pos.getZ());
        final double d = noiseRouter.ridges().compute(singlePointContext);
        info.add("NoiseRouter T: " + decimalFormat.format(noiseRouter.temperature().compute(singlePointContext)) + " V: " + decimalFormat.format(noiseRouter.vegetation().compute(singlePointContext)) + " C: " + decimalFormat.format(noiseRouter.continents().compute(singlePointContext)) + " E: " + decimalFormat.format(noiseRouter.erosion().compute(singlePointContext)) + " D: " + decimalFormat.format(noiseRouter.depth().compute(singlePointContext)) + " W: " + decimalFormat.format(d) + " PV: " + decimalFormat.format(NoiseRouterData.peaksAndValleys((float)d)) + " PS: " + decimalFormat.format(noiseRouter.preliminarySurfaceLevel().compute(singlePointContext)) + " N: " + decimalFormat.format(noiseRouter.finalDensity().compute(singlePointContext)));
    }
    
    private OptionalInt iterateNoiseColumn(final LevelHeightAccessor level, final RandomState random, final int x, final int z, final MutableObject<NoiseColumn> column, final Predicate<BlockState> stoppingState) {
        final NoiseSettings noiseSettings = this.settings.value().noiseSettings().clampToHeightAccessor(level);
        final int cellHeight = noiseSettings.getCellHeight();
        final int minY = noiseSettings.minY();
        final int i = Mth.floorDiv(minY, cellHeight);
        final int i2 = Mth.floorDiv(noiseSettings.height(), cellHeight);
        if (i2 <= 0) {
            return OptionalInt.empty();
        }
        BlockState[] blockStates;
        if (column == null) {
            blockStates = null;
        }
        else {
            blockStates = new BlockState[noiseSettings.height()];
            column.setValue(new NoiseColumn(minY, blockStates));
        }
        final int cellWidth = noiseSettings.getCellWidth();
        final int i3 = Math.floorDiv(x, cellWidth);
        final int i4 = Math.floorDiv(z, cellWidth);
        final int i5 = Math.floorMod(x, cellWidth);
        final int i6 = Math.floorMod(z, cellWidth);
        final int i7 = i3 * cellWidth;
        final int i8 = i4 * cellWidth;
        final double d = i5 / (double)cellWidth;
        final double d2 = i6 / (double)cellWidth;
        final NoiseChunk noiseChunk = new NoiseChunk(1, random, i7, i8, noiseSettings, DensityFunctions.BeardifierMarker.INSTANCE, this.settings.value(), this.globalFluidPicker.get(), Blender.empty());
        noiseChunk.initializeForFirstCellX();
        noiseChunk.advanceCellX(0);
        for (int i9 = i2 - 1; i9 >= 0; --i9) {
            noiseChunk.selectCellYZ(i9, 0);
            for (int i10 = cellHeight - 1; i10 >= 0; --i10) {
                final int i11 = (i + i9) * cellHeight + i10;
                final double d3 = i10 / (double)cellHeight;
                noiseChunk.updateForY(i11, d3);
                noiseChunk.updateForX(x, d);
                noiseChunk.updateForZ(z, d2);
                final BlockState interpolatedState = noiseChunk.getInterpolatedState();
                final BlockState blockState = (interpolatedState == null) ? this.settings.value().defaultBlock() : interpolatedState;
                if (blockStates != null) {
                    final int i12 = i9 * cellHeight + i10;
                    blockStates[i12] = blockState;
                }
                if (stoppingState != null && stoppingState.test(blockState)) {
                    noiseChunk.stopInterpolation();
                    return OptionalInt.of(i11 + 1);
                }
            }
        }
        noiseChunk.stopInterpolation();
        return OptionalInt.empty();
    }
    
    @Override
    public void buildSurface(final WorldGenRegion region, final StructureManager structureManager, final RandomState random, final ChunkAccess chunk) {
        if (!SharedConstants.debugVoidTerrain(chunk.getPos()) && !SharedConstants.DEBUG_DISABLE_SURFACE) {
            final WorldGenerationContext worldGenerationContext = new WorldGenerationContext(this, region, region.getMinecraftWorld());
            this.buildSurface(chunk, worldGenerationContext, random, structureManager, region.getBiomeManager(), region.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME), Blender.of(region));
        }
    }
    
    @VisibleForTesting
    public void buildSurface(final ChunkAccess chunk, final WorldGenerationContext context, final RandomState random, final StructureManager structureManager, final BiomeManager biomeManager, final Registry<Biome> biomes, final Blender blender) {
        final NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccess -> this.createNoiseChunk(chunkAccess, structureManager, blender, random));
        final NoiseGeneratorSettings noiseGeneratorSettings = this.settings.value();
        random.surfaceSystem().buildSurface(random, biomeManager, biomes, noiseGeneratorSettings.useLegacyRandomSource(), context, chunk, noiseChunk, noiseGeneratorSettings.surfaceRule());
    }
    
    @Override
    public void applyCarvers(final WorldGenRegion region, final long seed, final RandomState random, final BiomeManager biomeManager, final StructureManager structureManager, final ChunkAccess chunk) {
        if (!SharedConstants.DEBUG_DISABLE_CARVERS) {
            final BiomeManager biomeManager2 = biomeManager.withDifferentSource((x, y, z) -> super.biomeSource.getNoiseBiome(x, y, z, random.sampler()));
            final WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
            final int i = 8;
            final ChunkPos pos = chunk.getPos();
            final NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccess -> this.createNoiseChunk(chunkAccess, structureManager, Blender.of(region), random));
            final Aquifer aquifer = noiseChunk.aquifer();
            final CarvingContext carvingContext = new CarvingContext(this, region.registryAccess(), chunk.getHeightAccessorForGeneration(), noiseChunk, random, this.settings.value().surfaceRule(), region.getMinecraftWorld());
            final CarvingMask carvingMask = ((ProtoChunk)chunk).getOrCreateCarvingMask();
            for (int i2 = -8; i2 <= 8; ++i2) {
                for (int i3 = -8; i3 <= 8; ++i3) {
                    final ChunkPos chunkPos = new ChunkPos(pos.x + i2, pos.z + i3);
                    final ChunkAccess chunk2 = region.getChunk(chunkPos.x, chunkPos.z);
                    final BiomeGenerationSettings biomeGenerationSettings = chunk2.carverBiome(() -> this.getBiomeGenerationSettings(super.biomeSource.getNoiseBiome(QuartPos.fromBlock(chunkPos.getMinBlockX()), 0, QuartPos.fromBlock(chunkPos.getMinBlockZ()), random.sampler())));
                    final Iterable<Holder<ConfiguredWorldCarver<?>>> carvers = biomeGenerationSettings.getCarvers();
                    int i4 = 0;
                    for (final Holder<ConfiguredWorldCarver<?>> holder : carvers) {
                        final ConfiguredWorldCarver<?> configuredWorldCarver = holder.value();
                        worldgenRandom.setLargeFeatureSeed(seed + i4, chunkPos.x, chunkPos.z);
                        if (configuredWorldCarver.isStartChunk(worldgenRandom)) {
                            final ConfiguredWorldCarver<?> configuredWorldCarver2 = configuredWorldCarver;
                            final CarvingContext context = carvingContext;
                            final BiomeManager obj = biomeManager2;
                            Objects.requireNonNull(obj);
                            configuredWorldCarver2.carve(context, chunk, (Function)obj::getBiome, worldgenRandom, aquifer, chunkPos, carvingMask);
                        }
                        ++i4;
                    }
                }
            }
        }
    }
    
    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(final Blender blender, final RandomState randomState, final StructureManager structureManager, final ChunkAccess chunk) {
        final NoiseSettings noiseSettings = this.settings.value().noiseSettings().clampToHeightAccessor(chunk.getHeightAccessorForGeneration());
        final int minY = noiseSettings.minY();
        final int i = Mth.floorDiv(minY, noiseSettings.getCellHeight());
        final int i2 = Mth.floorDiv(noiseSettings.height(), noiseSettings.getCellHeight());
        return (i2 <= 0) ? CompletableFuture.completedFuture(chunk) : CompletableFuture.supplyAsync(() -> {
            final int sectionIndex = chunk.getSectionIndex(i1 * noiseSettings.getCellHeight() - 1 + minY);
            final int sectionIndex2 = chunk.getSectionIndex(minY);
            final HashSet<Object> set = Sets.newHashSet();
            for (int i3 = sectionIndex; i3 >= sectionIndex2; --i3) {
                final LevelChunkSection section = chunk.getSection(i3);
                section.acquire();
                set.add(section);
            }
            ChunkAccess var20;
            try {
                var20 = this.doFill(blender, structureManager, randomState, chunk, i, i1);
            }
            finally {
                set.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final LevelChunkSection levelChunkSection1 = iterator.next();
                    levelChunkSection1.release();
                }
            }
            return var20;
        }, Runnable::run);
    }
    
    private ChunkAccess doFill(final Blender blender, final StructureManager structureManager, final RandomState random, final ChunkAccess chunk, final int minCellY, final int cellCountY) {
        final NoiseChunk noiseChunk = chunk.getOrCreateNoiseChunk(chunkAccess -> this.createNoiseChunk(chunkAccess, structureManager, blender, random));
        final Heightmap heightmapUnprimed = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        final Heightmap heightmapUnprimed2 = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        final ChunkPos pos = chunk.getPos();
        final int minBlockX = pos.getMinBlockX();
        final int minBlockZ = pos.getMinBlockZ();
        final Aquifer aquifer = noiseChunk.aquifer();
        noiseChunk.initializeForFirstCellX();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final int cellWidth = noiseChunk.cellWidth();
        final int cellHeight = noiseChunk.cellHeight();
        final int i = 16 / cellWidth;
        final int i2 = 16 / cellWidth;
        for (int i3 = 0; i3 < i; ++i3) {
            noiseChunk.advanceCellX(i3);
            for (int i4 = 0; i4 < i2; ++i4) {
                int i5 = chunk.getSectionsCount() - 1;
                LevelChunkSection section = chunk.getSection(i5);
                for (int i6 = cellCountY - 1; i6 >= 0; --i6) {
                    noiseChunk.selectCellYZ(i6, i4);
                    for (int i7 = cellHeight - 1; i7 >= 0; --i7) {
                        final int i8 = (minCellY + i6) * cellHeight + i7;
                        final int i9 = i8 & 0xF;
                        final int sectionIndex = chunk.getSectionIndex(i8);
                        if (i5 != sectionIndex) {
                            i5 = sectionIndex;
                            section = chunk.getSection(sectionIndex);
                        }
                        final double d = i7 / (double)cellHeight;
                        noiseChunk.updateForY(i8, d);
                        for (int i10 = 0; i10 < cellWidth; ++i10) {
                            final int i11 = minBlockX + i3 * cellWidth + i10;
                            final int i12 = i11 & 0xF;
                            final double d2 = i10 / (double)cellWidth;
                            noiseChunk.updateForX(i11, d2);
                            for (int i13 = 0; i13 < cellWidth; ++i13) {
                                final int i14 = minBlockZ + i4 * cellWidth + i13;
                                final int i15 = i14 & 0xF;
                                final double d3 = i13 / (double)cellWidth;
                                noiseChunk.updateForZ(i14, d3);
                                BlockState interpolatedState = noiseChunk.getInterpolatedState();
                                if (interpolatedState == null) {
                                    interpolatedState = this.settings.value().defaultBlock();
                                }
                                interpolatedState = this.debugPreliminarySurfaceLevel(noiseChunk, i11, i8, i14, interpolatedState);
                                if (interpolatedState != NoiseBasedChunkGenerator.AIR && !SharedConstants.debugVoidTerrain(chunk.getPos())) {
                                    section.setBlockState(i12, i9, i15, interpolatedState, false);
                                    heightmapUnprimed.update(i12, i8, i15, interpolatedState);
                                    heightmapUnprimed2.update(i12, i8, i15, interpolatedState);
                                    if (aquifer.shouldScheduleFluidUpdate() && !interpolatedState.getFluidState().isEmpty()) {
                                        mutableBlockPos.set(i11, i8, i14);
                                        chunk.markPosForPostprocessing(mutableBlockPos);
                                    }
                                }
                            }
                        }
                    }
                }
            }
            noiseChunk.swapSlices();
        }
        noiseChunk.stopInterpolation();
        return chunk;
    }
    
    private BlockState debugPreliminarySurfaceLevel(final NoiseChunk chunk, final int x, final int y, final int z, BlockState state) {
        if (SharedConstants.DEBUG_AQUIFERS && z >= 0 && z % 4 == 0) {
            final int i = chunk.preliminarySurfaceLevel(x, z);
            final int i2 = i + 8;
            if (y == i2) {
                state = ((i2 < this.getSeaLevel()) ? Blocks.SLIME_BLOCK.defaultBlockState() : Blocks.HONEY_BLOCK.defaultBlockState());
            }
        }
        return state;
    }
    
    @Override
    public int getGenDepth() {
        return this.settings.value().noiseSettings().height();
    }
    
    @Override
    public int getSeaLevel() {
        return this.settings.value().seaLevel();
    }
    
    @Override
    public int getMinY() {
        return this.settings.value().noiseSettings().minY();
    }
    
    @Override
    public void spawnOriginalMobs(final WorldGenRegion region) {
        if (!this.settings.value().disableMobGeneration()) {
            final ChunkPos center = region.getCenter();
            final Holder<Biome> biome = region.getBiome(center.getWorldPosition().atY(region.getMaxY()));
            final WorldgenRandom worldgenRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
            worldgenRandom.setDecorationSeed(region.getSeed(), center.getMinBlockX(), center.getMinBlockZ());
            NaturalSpawner.spawnMobsForChunkGeneration(region, biome, center, worldgenRandom);
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(generator -> generator.biomeSource), NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(generator -> generator.settings)).apply(instance, instance.stable(NoiseBasedChunkGenerator::new)));
        AIR = Blocks.AIR.defaultBlockState();
    }
}
