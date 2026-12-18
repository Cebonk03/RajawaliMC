package org.bukkit.craftbukkit.generator;

import com.google.common.base.Preconditions;
import com.mojang.serialization.MapCodec;
import io.papermc.paper.FeatureHooks;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.bukkit.craftbukkit.CraftHeightMap;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;

public class CustomChunkGenerator extends InternalChunkGenerator {
   private final ChunkGenerator delegate;
   private final org.bukkit.generator.ChunkGenerator generator;
   private final ServerLevel world;
   private final Random random = new Random();
   private boolean newApi;
   private boolean implementBaseHeight = true;

   public CustomChunkGenerator(ServerLevel world, ChunkGenerator delegate, org.bukkit.generator.ChunkGenerator generator) {
      super(delegate.getBiomeSource(), delegate.generationSettingsGetter);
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
   public void createStructures(
      RegistryAccess registryManager,
      ChunkGeneratorStructureState placementCalculator,
      StructureManager structureAccessor,
      ChunkAccess chunk,
      StructureTemplateManager structureTemplateManager,
      ResourceKey<Level> dimension
   ) {
      WorldgenRandom random = getSeededRandom();
      int x = chunk.getPos().x;
      int z = chunk.getPos().z;
      random.setSeed(Mth.getSeed(x, "should-structures".hashCode(), z) ^ this.world.getSeed());
      if (this.generator.shouldGenerateStructures(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
         super.createStructures(registryManager, placementCalculator, structureAccessor, chunk, structureTemplateManager, dimension);
      }
   }

   @Override
   public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState noiseConfig, ChunkAccess chunk) {
      WorldgenRandom random = getSeededRandom();
      int x = chunk.getPos().x;
      int z = chunk.getPos().z;
      random.setSeed(Mth.getSeed(x, "should-surface".hashCode(), z) ^ region.getSeed());
      if (this.generator.shouldGenerateSurface(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
         this.delegate.buildSurface(region, structures, noiseConfig, chunk);
      }

      CraftChunkData chunkData = new CraftChunkData(this.world.getWorld(), chunk);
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
      if (!this.newApi) {
         this.random.setSeed(x * 341873128712L + z * 132897987541L);
         CustomChunkGenerator.CustomBiomeGrid biomegrid = new CustomChunkGenerator.CustomBiomeGrid(chunk);

         org.bukkit.generator.ChunkGenerator.ChunkData data;
         try {
            if (this.generator.isParallelCapable()) {
               data = this.generator.generateChunkData(this.world.getWorld(), this.random, x, z, biomegrid);
            } else {
               synchronized (this) {
                  data = this.generator.generateChunkData(this.world.getWorld(), this.random, x, z, biomegrid);
               }
            }
         } catch (UnsupportedOperationException exception) {
            this.newApi = true;
            return;
         }

         Preconditions.checkArgument(data instanceof OldCraftChunkData, "Plugins must use createChunkData(World) rather than implementing ChunkData: %s", data);
         OldCraftChunkData craftData = (OldCraftChunkData)data;
         LevelChunkSection[] sections = craftData.getRawChunkData();
         LevelChunkSection[] csect = chunk.getSections();
         int scnt = Math.min(csect.length, sections.length);

         for (int sec = 0; sec < scnt; sec++) {
            if (sections[sec] != null) {
               LevelChunkSection section = sections[sec];
               LevelChunkSection oldSection = csect[sec];

               for (int biomeX = 0; biomeX < 4; biomeX++) {
                  for (int biomeY = 0; biomeY < 4; biomeY++) {
                     for (int biomeZ = 0; biomeZ < 4; biomeZ++) {
                        section.setBiome(biomeX, biomeY, biomeZ, oldSection.getNoiseBiome(biomeX, biomeY, biomeZ));
                     }
                  }
               }

               csect[sec] = section;
            }
         }

         if (craftData.getTiles() != null) {
            for (BlockPos pos : craftData.getTiles()) {
               int tx = pos.getX();
               int ty = pos.getY();
               int tz = pos.getZ();
               BlockState block = craftData.getTypeId(tx, ty, tz);
               if (block.hasBlockEntity()) {
                  BlockEntity blockEntity = ((EntityBlock)block.getBlock()).newBlockEntity(new BlockPos((x << 4) + tx, ty, (z << 4) + tz), block);
                  chunk.setBlockEntity(blockEntity);
               }
            }
         }
      }
   }

   @Override
   public void applyCarvers(
      WorldGenRegion chunkRegion, long seed, RandomState noiseConfig, BiomeManager biomeAccess, StructureManager structureAccessor, ChunkAccess chunk
   ) {
      WorldgenRandom random = getSeededRandom();
      int x = chunk.getPos().x;
      int z = chunk.getPos().z;
      random.setSeed(Mth.getSeed(x, "should-caves".hashCode(), z) ^ chunkRegion.getSeed());
      if (this.generator.shouldGenerateCaves(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
         this.delegate.applyCarvers(chunkRegion, seed, noiseConfig, biomeAccess, structureAccessor, chunk);
      }

      CraftChunkData chunkData = new CraftChunkData(this.world.getWorld(), chunk);
      random.setDecorationSeed(seed, 0, 0);
      this.generator.generateCaves(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, chunkData);
      chunkData.breakLink();
   }

   @Override
   public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState noiseConfig, StructureManager structureAccessor, ChunkAccess chunk) {
      CompletableFuture<ChunkAccess> future = null;
      WorldgenRandom random = getSeededRandom();
      int x = chunk.getPos().x;
      int z = chunk.getPos().z;
      random.setSeed(Mth.getSeed(x, "should-noise".hashCode(), z) ^ this.world.getSeed());
      if (this.generator.shouldGenerateNoise(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
         future = this.delegate.fillFromNoise(blender, noiseConfig, structureAccessor, chunk);
      }

      Function<ChunkAccess, ChunkAccess> function = ichunkaccess1 -> {
         CraftChunkData chunkData = new CraftChunkData(this.world.getWorld(), ichunkaccess1);
         random.setSeed(x * 341873128712L + z * 132897987541L);
         this.generator.generateNoise(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, chunkData);
         chunkData.breakLink();
         return ichunkaccess1;
      };
      return future == null ? CompletableFuture.supplyAsync(() -> function.apply(chunk), FeatureHooks.getWorldgenExecutor()) : future.thenApply(function);
   }

   @Override
   public int getBaseHeight(int x, int z, Heightmap.Types heightmap, LevelHeightAccessor world, RandomState noiseConfig) {
      if (this.implementBaseHeight) {
         try {
            WorldgenRandom random = getSeededRandom();
            int xChunk = x >> 4;
            int zChunk = z >> 4;
            random.setSeed(xChunk * 341873128712L + zChunk * 132897987541L);
            return this.generator.getBaseHeight(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z, CraftHeightMap.fromNMS(heightmap));
         } catch (UnsupportedOperationException exception) {
            this.implementBaseHeight = false;
         }
      }

      return this.delegate.getBaseHeight(x, z, heightmap, world, noiseConfig);
   }

   @Override
   public WeightedList<MobSpawnSettings.SpawnerData> getMobsAt(Holder<Biome> biome, StructureManager accessor, MobCategory group, BlockPos pos) {
      return this.delegate.getMobsAt(biome, accessor, group, pos);
   }

   @Override
   public void applyBiomeDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager structureManager) {
      WorldgenRandom random = getSeededRandom();
      int x = chunk.getPos().x;
      int z = chunk.getPos().z;
      random.setSeed(Mth.getSeed(x, "should-decoration".hashCode(), z) ^ level.getSeed());
      super.applyBiomeDecoration(
         level, chunk, structureManager, this.generator.shouldGenerateDecorations(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)
      );
   }

   @Override
   public void addDebugScreenInfo(List<String> text, RandomState noiseConfig, BlockPos pos) {
      this.delegate.addDebugScreenInfo(text, noiseConfig, pos);
   }

   @Override
   public void spawnOriginalMobs(WorldGenRegion region) {
      WorldgenRandom random = getSeededRandom();
      int x = region.getCenter().x;
      int z = region.getCenter().z;
      random.setSeed(Mth.getSeed(x, "should-mobs".hashCode(), z) ^ region.getSeed());
      if (this.generator.shouldGenerateMobs(this.world.getWorld(), new RandomSourceWrapper.RandomWrapper(random), x, z)) {
         this.delegate.spawnOriginalMobs(region);
      }
   }

   @Override
   public int getSpawnHeight(LevelHeightAccessor world) {
      return this.delegate.getSpawnHeight(world);
   }

   @Override
   public int getGenDepth() {
      return this.delegate.getGenDepth();
   }

   @Override
   public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor world, RandomState noiseConfig) {
      return this.delegate.getBaseColumn(x, z, world, noiseConfig);
   }

   @Override
   protected MapCodec<? extends ChunkGenerator> codec() {
      return MapCodec.unit((Supplier<? extends ChunkGenerator>)null);
   }

   @Deprecated
   private class CustomBiomeGrid implements org.bukkit.generator.ChunkGenerator.BiomeGrid {
      private final ChunkAccess biome;

      public CustomBiomeGrid(ChunkAccess biome) {
         this.biome = biome;
      }

      @Override
      public org.bukkit.block.Biome getBiome(int x, int z) {
         return this.getBiome(x, 0, z);
      }

      @Override
      public void setBiome(int x, int z, org.bukkit.block.Biome bio) {
         for (int y = CustomChunkGenerator.this.world.getWorld().getMinHeight(); y < CustomChunkGenerator.this.world.getWorld().getMaxHeight(); y += 4) {
            this.setBiome(x, y, z, bio);
         }
      }

      @Override
      public org.bukkit.block.Biome getBiome(int x, int y, int z) {
         return CraftBiome.minecraftHolderToBukkit(this.biome.getNoiseBiome(x >> 2, y >> 2, z >> 2));
      }

      @Override
      public void setBiome(int x, int y, int z, org.bukkit.block.Biome bio) {
         Preconditions.checkArgument(bio != org.bukkit.block.Biome.CUSTOM, "Cannot set the biome to %s", bio);
         this.biome.setBiome(x >> 2, y >> 2, z >> 2, CraftBiome.bukkitToMinecraftHolder(bio));
      }
   }
}
