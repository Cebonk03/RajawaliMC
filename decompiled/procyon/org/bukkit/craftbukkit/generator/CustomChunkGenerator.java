// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator;

import org.bukkit.craftbukkit.block.CraftBiome;
import java.util.function.Supplier;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.NoiseColumn;
import java.util.List;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import org.bukkit.craftbukkit.CraftHeightMap;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import java.util.function.Function;
import io.papermc.paper.FeatureHooks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.BlockPos;
import com.google.common.base.Preconditions;
import org.bukkit.World;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.server.level.WorldGenRegion;
import org.bukkit.generator.WorldInfo;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import java.util.Random;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class CustomChunkGenerator extends InternalChunkGenerator
{
    private final ChunkGenerator delegate;
    private final org.bukkit.generator.ChunkGenerator generator;
    private final ServerLevel world;
    private final Random random;
    private boolean newApi;
    private boolean implementBaseHeight;
    
    public CustomChunkGenerator(final ServerLevel world, final ChunkGenerator delegate, final org.bukkit.generator.ChunkGenerator generator) {
        super(delegate.getBiomeSource(), delegate.generationSettingsGetter);
        this.random = new Random();
        this.implementBaseHeight = true;
        this.world = world;
        this.delegate = delegate;
        this.generator = generator;
    }
    
    public ChunkGenerator getDelegate() {
        return this.delegate;
    }
    
    private static WorldgenRandom getSeededRandom() {
        return new WorldgenRandom(new LegacyRandomSource(0L));
    }
    
    @Override
    public BiomeSource getBiomeSource() {
        return this.delegate.getBiomeSource();
    }
    
    @Override
    public int getMinY() {
        return this.delegate.getMinY();
    }
    
    @Override
    public int getSeaLevel() {
        return this.delegate.getSeaLevel();
    }
    
    @Override
    public void createStructures(final RegistryAccess registryManager, final ChunkGeneratorStructureState placementCalculator, final StructureManager structureAccessor, final ChunkAccess chunk, final StructureTemplateManager structureTemplateManager, final ResourceKey<Level> dimension) {
        final WorldgenRandom random = getSeededRandom();
        final int x = chunk.getPos().x;
        final int z = chunk.getPos().z;
        random.setSeed(Mth.getSeed(x, "should-structures".hashCode(), z) ^ this.world.getSeed());
        if (this.generator.shouldGenerateStructures(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
            super.createStructures(registryManager, placementCalculator, structureAccessor, chunk, structureTemplateManager, dimension);
        }
    }
    
    @Override
    public void buildSurface(final WorldGenRegion region, final StructureManager structures, final RandomState noiseConfig, final ChunkAccess chunk) {
        WorldgenRandom random = getSeededRandom();
        final int x = chunk.getPos().x;
        final int z = chunk.getPos().z;
        random.setSeed(Mth.getSeed(x, "should-surface".hashCode(), z) ^ region.getSeed());
        if (this.generator.shouldGenerateSurface(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
            this.delegate.buildSurface(region, structures, noiseConfig, chunk);
        }
        final CraftChunkData chunkData = new CraftChunkData(this.world.getWorld(), chunk);
        random.setSeed(x * 341873128712L + z * 132897987541L);
        this.generator.generateSurface(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, chunkData);
        if (this.generator.shouldGenerateBedrock()) {
            random = getSeededRandom();
            random.setSeed(x * 341873128712L + z * 132897987541L);
        }
        random = getSeededRandom();
        random.setSeed(x * 341873128712L + z * 132897987541L);
        this.generator.generateBedrock(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, chunkData);
        chunkData.breakLink();
        if (this.newApi) {
            return;
        }
        this.random.setSeed(x * 341873128712L + z * 132897987541L);
        final CustomBiomeGrid biomegrid = new CustomBiomeGrid(chunk);
        org.bukkit.generator.ChunkGenerator.ChunkData data;
        try {
            if (this.generator.isParallelCapable()) {
                data = this.generator.generateChunkData(this.world.getWorld(), this.random, x, z, biomegrid);
            }
            else {
                synchronized (this) {
                    data = this.generator.generateChunkData(this.world.getWorld(), this.random, x, z, biomegrid);
                }
            }
        }
        catch (final UnsupportedOperationException exception) {
            this.newApi = true;
            return;
        }
        Preconditions.checkArgument(data instanceof OldCraftChunkData, "Plugins must use createChunkData(World) rather than implementing ChunkData: %s", data);
        final OldCraftChunkData craftData = (OldCraftChunkData)data;
        final LevelChunkSection[] sections = craftData.getRawChunkData();
        final LevelChunkSection[] csect = chunk.getSections();
        for (int scnt = Math.min(csect.length, sections.length), sec = 0; sec < scnt; ++sec) {
            if (sections[sec] != null) {
                final LevelChunkSection section = sections[sec];
                final LevelChunkSection oldSection = csect[sec];
                for (int biomeX = 0; biomeX < 4; ++biomeX) {
                    for (int biomeY = 0; biomeY < 4; ++biomeY) {
                        for (int biomeZ = 0; biomeZ < 4; ++biomeZ) {
                            section.setBiome(biomeX, biomeY, biomeZ, oldSection.getNoiseBiome(biomeX, biomeY, biomeZ));
                        }
                    }
                }
                csect[sec] = section;
            }
        }
        if (craftData.getTiles() != null) {
            for (final BlockPos pos : craftData.getTiles()) {
                final int tx = pos.getX();
                final int ty = pos.getY();
                final int tz = pos.getZ();
                final BlockState block = craftData.getTypeId(tx, ty, tz);
                if (block.hasBlockEntity()) {
                    final BlockEntity blockEntity = ((EntityBlock)block.getBlock()).newBlockEntity(new BlockPos((x << 4) + tx, ty, (z << 4) + tz), block);
                    chunk.setBlockEntity(blockEntity);
                }
            }
        }
    }
    
    @Override
    public void applyCarvers(final WorldGenRegion chunkRegion, final long seed, final RandomState noiseConfig, final BiomeManager biomeAccess, final StructureManager structureAccessor, final ChunkAccess chunk) {
        final WorldgenRandom random = getSeededRandom();
        final int x = chunk.getPos().x;
        final int z = chunk.getPos().z;
        random.setSeed(Mth.getSeed(x, "should-caves".hashCode(), z) ^ chunkRegion.getSeed());
        if (this.generator.shouldGenerateCaves(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
            this.delegate.applyCarvers(chunkRegion, seed, noiseConfig, biomeAccess, structureAccessor, chunk);
        }
        final CraftChunkData chunkData = new CraftChunkData(this.world.getWorld(), chunk);
        random.setDecorationSeed(seed, 0, 0);
        this.generator.generateCaves(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, chunkData);
        chunkData.breakLink();
    }
    
    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(final Blender blender, final RandomState noiseConfig, final StructureManager structureAccessor, final ChunkAccess chunk) {
        CompletableFuture<ChunkAccess> future = null;
        final WorldgenRandom random = getSeededRandom();
        final int x = chunk.getPos().x;
        final int z = chunk.getPos().z;
        random.setSeed(Mth.getSeed(x, "should-noise".hashCode(), z) ^ this.world.getSeed());
        if (this.generator.shouldGenerateNoise(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
            future = this.delegate.fillFromNoise(blender, noiseConfig, structureAccessor, chunk);
        }
        final Function<ChunkAccess, ChunkAccess> function = (Function<ChunkAccess, ChunkAccess>)(ichunkaccess1 -> {
            final CraftChunkData chunkData = new CraftChunkData(this.world.getWorld(), ichunkaccess1);
            random.setSeed(x * 341873128712L + z * 132897987541L);
            this.generator.generateNoise(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, chunkData);
            chunkData.breakLink();
            return ichunkaccess1;
        });
        return (future == null) ? CompletableFuture.supplyAsync(() -> function.apply(chunk), FeatureHooks.getWorldgenExecutor()) : future.thenApply((Function<? super ChunkAccess, ? extends ChunkAccess>)function);
    }
    
    @Override
    public int getBaseHeight(final int x, final int z, final Heightmap.Types heightmap, final LevelHeightAccessor world, final RandomState noiseConfig) {
        if (this.implementBaseHeight) {
            try {
                final WorldgenRandom random = getSeededRandom();
                final int xChunk = x >> 4;
                final int zChunk = z >> 4;
                random.setSeed(xChunk * 341873128712L + zChunk * 132897987541L);
                return this.generator.getBaseHeight(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, CraftHeightMap.fromNMS(heightmap));
            }
            catch (final UnsupportedOperationException exception) {
                this.implementBaseHeight = false;
            }
        }
        return this.delegate.getBaseHeight(x, z, heightmap, world, noiseConfig);
    }
    
    @Override
    public WeightedList<MobSpawnSettings.SpawnerData> getMobsAt(final Holder<Biome> biome, final StructureManager accessor, final MobCategory group, final BlockPos pos) {
        return this.delegate.getMobsAt(biome, accessor, group, pos);
    }
    
    @Override
    public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) {
        final WorldgenRandom random = getSeededRandom();
        final int x = chunk.getPos().x;
        final int z = chunk.getPos().z;
        random.setSeed(Mth.getSeed(x, "should-decoration".hashCode(), z) ^ level.getSeed());
        super.applyBiomeDecoration(level, chunk, structureManager, this.generator.shouldGenerateDecorations(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z));
    }
    
    @Override
    public void addDebugScreenInfo(final List<String> text, final RandomState noiseConfig, final BlockPos pos) {
        this.delegate.addDebugScreenInfo(text, noiseConfig, pos);
    }
    
    @Override
    public void spawnOriginalMobs(final WorldGenRegion region) {
        final WorldgenRandom random = getSeededRandom();
        final int x = region.getCenter().x;
        final int z = region.getCenter().z;
        random.setSeed(Mth.getSeed(x, "should-mobs".hashCode(), z) ^ region.getSeed());
        if (this.generator.shouldGenerateMobs(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
            this.delegate.spawnOriginalMobs(region);
        }
    }
    
    @Override
    public int getSpawnHeight(final LevelHeightAccessor world) {
        return this.delegate.getSpawnHeight(world);
    }
    
    @Override
    public int getGenDepth() {
        return this.delegate.getGenDepth();
    }
    
    @Override
    public NoiseColumn getBaseColumn(final int x, final int z, final LevelHeightAccessor world, final RandomState noiseConfig) {
        return this.delegate.getBaseColumn(x, z, world, noiseConfig);
    }
    
    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return MapCodec.unit((Supplier<? extends ChunkGenerator>)null);
    }
    
    @Deprecated
    private class CustomBiomeGrid implements BiomeGrid
    {
        private final ChunkAccess biome;
        
        public CustomBiomeGrid(final ChunkAccess biome) {
            this.biome = biome;
        }
        
        @Override
        public org.bukkit.block.Biome getBiome(final int x, final int z) {
            return this.getBiome(x, 0, z);
        }
        
        @Override
        public void setBiome(final int x, final int z, final org.bukkit.block.Biome bio) {
            for (int y = CustomChunkGenerator.this.world.getWorld().getMinHeight(); y < CustomChunkGenerator.this.world.getWorld().getMaxHeight(); y += 4) {
                this.setBiome(x, y, z, bio);
            }
        }
        
        @Override
        public org.bukkit.block.Biome getBiome(final int x, final int y, final int z) {
            return CraftBiome.minecraftHolderToBukkit(this.biome.getNoiseBiome(x >> 2, y >> 2, z >> 2));
        }
        
        @Override
        public void setBiome(final int x, final int y, final int z, final org.bukkit.block.Biome bio) {
            Preconditions.checkArgument(bio != org.bukkit.block.Biome.CUSTOM, "Cannot set the biome to %s", bio);
            this.biome.setBiome(x >> 2, y >> 2, z >> 2, CraftBiome.bukkitToMinecraftHolder(bio));
        }
    }
}
