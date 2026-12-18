// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.NoiseColumn;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.StructureManager;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.core.HolderSet;
import java.util.stream.Stream;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import org.spigotmc.SpigotWorldConfig;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.function.Function;
import net.minecraft.util.Util;
import java.util.Objects;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class FlatLevelSource extends ChunkGenerator
{
    public static final MapCodec<FlatLevelSource> CODEC;
    private final FlatLevelGeneratorSettings settings;
    
    public FlatLevelSource(final FlatLevelGeneratorSettings settings) {
        this(settings, new FixedBiomeSource(settings.getBiome()));
    }
    
    public FlatLevelSource(final FlatLevelGeneratorSettings settings, final BiomeSource biomeSource) {
        Objects.requireNonNull(settings);
        super(biomeSource, (Function<Holder<Biome>, BiomeGenerationSettings>)Util.memoize(settings::adjustGenerationSettings));
        this.settings = settings;
    }
    
    @Override
    public ChunkGeneratorStructureState createState(final HolderLookup<StructureSet> structureSetLookup, final RandomState randomState, final long seed, final SpigotWorldConfig conf) {
        final Stream<Holder<StructureSet>> stream = this.settings.structureOverrides().map((Function<? super HolderSet<StructureSet>, ? extends Stream<Holder<StructureSet>>>)HolderSet::stream).orElseGet(() -> structureSetLookup.listElements().map(reference -> reference));
        return ChunkGeneratorStructureState.createForFlat(randomState, seed, super.biomeSource, stream, conf);
    }
    
    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return FlatLevelSource.CODEC;
    }
    
    public FlatLevelGeneratorSettings settings() {
        return this.settings;
    }
    
    @Override
    public void buildSurface(final WorldGenRegion region, final StructureManager structureManager, final RandomState random, final ChunkAccess chunk) {
    }
    
    @Override
    public int getSpawnHeight(final LevelHeightAccessor level) {
        return level.getMinY() + Math.min(level.getHeight(), this.settings.getLayers().size());
    }
    
    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(final Blender blender, final RandomState randomState, final StructureManager structureManager, final ChunkAccess chunk) {
        final List<BlockState> layers = this.settings.getLayers();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final Heightmap heightmapUnprimed = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        final Heightmap heightmapUnprimed2 = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        for (int i = 0; i < Math.min(chunk.getHeight(), layers.size()); ++i) {
            final BlockState blockState = layers.get(i);
            if (blockState != null) {
                final int i2 = chunk.getMinY() + i;
                for (int i3 = 0; i3 < 16; ++i3) {
                    for (int i4 = 0; i4 < 16; ++i4) {
                        chunk.setBlockState(mutableBlockPos.set(i3, i2, i4), blockState);
                        heightmapUnprimed.update(i3, i2, i4, blockState);
                        heightmapUnprimed2.update(i3, i2, i4, blockState);
                    }
                }
            }
        }
        return CompletableFuture.completedFuture(chunk);
    }
    
    @Override
    public int getBaseHeight(final int x, final int z, final Heightmap.Types type, final LevelHeightAccessor level, final RandomState random) {
        final List<BlockState> layers = this.settings.getLayers();
        for (int min = Math.min(layers.size() - 1, level.getMaxY()); min >= 0; --min) {
            final BlockState blockState = layers.get(min);
            if (blockState != null && type.isOpaque().test(blockState)) {
                return level.getMinY() + min + 1;
            }
        }
        return level.getMinY();
    }
    
    @Override
    public NoiseColumn getBaseColumn(final int x, final int z, final LevelHeightAccessor height, final RandomState random) {
        return new NoiseColumn(height.getMinY(), this.settings.getLayers().stream().limit(height.getHeight()).map(state -> (state == null) ? Blocks.AIR.defaultBlockState() : state).toArray(BlockState[]::new));
    }
    
    @Override
    public void addDebugScreenInfo(final List<String> info, final RandomState random, final BlockPos pos) {
    }
    
    @Override
    public void applyCarvers(final WorldGenRegion region, final long seed, final RandomState random, final BiomeManager biomeManager, final StructureManager structureManager, final ChunkAccess chunk) {
    }
    
    @Override
    public void spawnOriginalMobs(final WorldGenRegion region) {
    }
    
    @Override
    public int getMinY() {
        return 0;
    }
    
    @Override
    public int getGenDepth() {
        return 384;
    }
    
    @Override
    public int getSeaLevel() {
        return -63;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(FlatLevelGeneratorSettings.CODEC.fieldOf("settings").forGetter(FlatLevelSource::settings)).apply(instance, instance.stable(FlatLevelSource::new)));
    }
}
