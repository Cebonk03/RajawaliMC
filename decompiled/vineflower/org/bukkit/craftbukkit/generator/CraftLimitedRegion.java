package org.bukkit.craftbukkit.generator;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;
import io.papermc.paper.block.fluid.FluidData;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.storage.TagValueInput;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftRegionAccessor;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.util.BoundingBox;
import org.slf4j.Logger;

public class CraftLimitedRegion extends CraftRegionAccessor implements LimitedRegion {
   private static final Logger LOGGER = LogUtils.getLogger();
   private final WeakReference<WorldGenLevel> weakAccess;
   private final int centerChunkX;
   private final int centerChunkZ;
   private final int buffer = 16;
   private final BoundingBox region;
   boolean entitiesLoaded = false;
   private final List<Entity> entities = new ArrayList<>();
   private final List<Entity> outsideEntities = new ArrayList<>();

   public CraftLimitedRegion(WorldGenLevel access, ChunkPos center) {
      this.weakAccess = new WeakReference<>(access);
      this.centerChunkX = center.x;
      this.centerChunkZ = center.z;
      World world = access.getMinecraftWorld().getWorld();
      int xCenter = this.centerChunkX << 4;
      int zCenter = this.centerChunkZ << 4;
      int xMin = xCenter - this.getBuffer();
      int zMin = zCenter - this.getBuffer();
      int xMax = xCenter + this.getBuffer() + 16;
      int zMax = zCenter + this.getBuffer() + 16;
      this.region = new BoundingBox(xMin, world.getMinHeight(), zMin, xMax, world.getMaxHeight(), zMax);
   }

   @Override
   public WorldGenLevel getHandle() {
      WorldGenLevel handle = this.weakAccess.get();
      Preconditions.checkState(handle != null, "GeneratorAccessSeed no longer present, are you using it in a different tick?");
      return handle;
   }

   public void loadEntities() {
      if (!this.entitiesLoaded) {
         WorldGenLevel access = this.getHandle();

         for (int x = -(16 >> 4); x <= 16 >> 4; x++) {
            for (int z = -(16 >> 4); z <= 16 >> 4; z++) {
               ProtoChunk chunk = (ProtoChunk)access.getChunk(this.centerChunkX + x, this.centerChunkZ + z);

               for (CompoundTag compound : chunk.getEntities()) {
                  EntityType.loadEntityRecursive(compound, access.getMinecraftWorld(), EntitySpawnReason.LOAD, entity -> {
                     if (this.region.contains(entity.getX(), entity.getY(), entity.getZ())) {
                        entity.generation = true;
                        this.entities.add(entity);
                     } else {
                        this.outsideEntities.add(entity);
                     }

                     return entity;
                  });
               }
            }
         }

         this.entitiesLoaded = true;
      }
   }

   public void saveEntities() {
      WorldGenLevel access = this.getHandle();
      if (this.entitiesLoaded) {
         for (int x = -(16 >> 4); x <= 16 >> 4; x++) {
            for (int z = -(16 >> 4); z <= 16 >> 4; z++) {
               ProtoChunk chunk = (ProtoChunk)access.getChunk(this.centerChunkX + x, this.centerChunkZ + z);
               chunk.getEntities().clear();
            }
         }
      }

      for (Entity entity : this.entities) {
         if (entity.isAlive()) {
            Preconditions.checkState(this.region.contains(entity.getX(), entity.getY(), entity.getZ()), "Entity %s is not in the region", entity);
            access.addFreshEntityWithPassengers(entity);
         }
      }

      for (Entity entity : this.outsideEntities) {
         access.addFreshEntityWithPassengers(entity);
      }
   }

   public void breakLink() {
      this.weakAccess.clear();
   }

   @Override
   public int getBuffer() {
      return 16;
   }

   @Override
   public boolean isInRegion(Location location) {
      return this.region.contains(location.getX(), location.getY(), location.getZ());
   }

   @Override
   public boolean isInRegion(int x, int y, int z) {
      return this.region.contains(x, y, z);
   }

   @Override
   public List<BlockState> getTileEntities() {
      List<BlockState> blockStates = new ArrayList<>();

      for (int x = -(16 >> 4); x <= 16 >> 4; x++) {
         for (int z = -(16 >> 4); z <= 16 >> 4; z++) {
            ProtoChunk chunk = (ProtoChunk)this.getHandle().getChunk(this.centerChunkX + x, this.centerChunkZ + z);

            for (BlockPos position : chunk.getBlockEntitiesPos()) {
               blockStates.add(this.getBlockState(position.getX(), position.getY(), position.getZ()));
            }
         }
      }

      return blockStates;
   }

   @Override
   public org.bukkit.block.Biome getBiome(int x, int y, int z) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      return super.getBiome(x, y, z);
   }

   @Override
   public org.bukkit.block.Biome getComputedBiome(int x, int y, int z) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      return super.getComputedBiome(x, y, z);
   }

   @Override
   public void setBiome(int x, int y, int z, Holder<Biome> biomeBase) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      ChunkAccess chunk = this.getHandle().getChunk(x >> 4, z >> 4, ChunkStatus.EMPTY);
      chunk.setBiome(x >> 2, y >> 2, z >> 2, biomeBase);
   }

   @Override
   public BlockState getBlockState(int x, int y, int z) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      return super.getBlockState(x, y, z);
   }

   @Override
   public BlockData getBlockData(int x, int y, int z) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      return super.getBlockData(x, y, z);
   }

   @Override
   public Material getType(int x, int y, int z) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      return super.getType(x, y, z);
   }

   @Override
   public void setBlockData(int x, int y, int z, BlockData blockData) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      super.setBlockData(x, y, z, blockData);
   }

   @Override
   public int getHighestBlockYAt(int x, int z) {
      Preconditions.checkArgument(this.isInRegion(x, this.region.getCenter().getBlockY(), z), "Coordinates %s, %s are not in the region", x, z);
      return super.getHighestBlockYAt(x, z);
   }

   @Override
   public int getHighestBlockYAt(Location location) {
      Preconditions.checkArgument(
         this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", location.getBlockX(), location.getBlockY(), location.getBlockZ()
      );
      return super.getHighestBlockYAt(location);
   }

   @Override
   public int getHighestBlockYAt(int x, int z, HeightMap heightMap) {
      Preconditions.checkArgument(this.isInRegion(x, this.region.getCenter().getBlockY(), z), "Coordinates %s, %s are not in the region", x, z);
      return super.getHighestBlockYAt(x, z, heightMap);
   }

   @Override
   public int getHighestBlockYAt(Location location, HeightMap heightMap) {
      Preconditions.checkArgument(
         this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", location.getBlockX(), location.getBlockY(), location.getBlockZ()
      );
      return super.getHighestBlockYAt(location, heightMap);
   }

   @Override
   public boolean generateTree(Location location, Random random, TreeType treeType) {
      Preconditions.checkArgument(
         this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", location.getBlockX(), location.getBlockY(), location.getBlockZ()
      );
      return super.generateTree(location, random, treeType);
   }

   @Override
   public boolean generateTree(Location location, Random random, TreeType treeType, Consumer<? super BlockState> consumer) {
      Preconditions.checkArgument(
         this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", location.getBlockX(), location.getBlockY(), location.getBlockZ()
      );
      return super.generateTree(location, random, treeType, consumer);
   }

   public Collection<Entity> getNMSEntities() {
      this.loadEntities();
      return new ArrayList<>(this.entities);
   }

   @Override
   public <T extends org.bukkit.entity.Entity> T spawn(Location location, Class<T> clazz, Consumer<? super T> function, CreatureSpawnEvent.SpawnReason reason) throws IllegalArgumentException {
      Preconditions.checkArgument(
         this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", location.getBlockX(), location.getBlockY(), location.getBlockZ()
      );
      return super.spawn(location, clazz, function, reason);
   }

   @Override
   public void addEntityToWorld(Entity entity, CreatureSpawnEvent.SpawnReason reason) {
      this.entities.add(entity);
   }

   @Override
   public void addEntityWithPassengers(Entity entity, CreatureSpawnEvent.SpawnReason reason) {
      this.entities.add(entity);
   }

   @Override
   public void setBlockState(int x, int y, int z, BlockState state) {
      BlockPos pos = new BlockPos(x, y, z);
      if (!state.getBlockData().matches(this.getHandle().getBlockState(pos).createCraftBlockData())) {
         throw new IllegalArgumentException(
            "BlockData does not match! Expected "
               + state.getBlockData().getAsString(false)
               + ", got "
               + this.getHandle().getBlockState(pos).createCraftBlockData().getAsString(false)
         );
      }

      try (ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "CraftLimitedRegion@" + pos.toShortString(), LOGGER)) {
         this.getHandle()
            .getBlockEntity(pos)
            .loadWithComponents(TagValueInput.create(problemReporter, this.getHandle().registryAccess(), ((CraftBlockEntityState)state).getSnapshotNBT()));
      }
   }

   @Override
   public void scheduleBlockUpdate(int x, int y, int z) {
      BlockPos position = new BlockPos(x, y, z);
      this.getHandle().scheduleTick(position, this.getHandle().getBlockState(position).getBlock(), 0);
   }

   @Override
   public void scheduleFluidUpdate(int x, int y, int z) {
      BlockPos position = new BlockPos(x, y, z);
      this.getHandle().scheduleTick(position, this.getHandle().getFluidState(position).getType(), 0);
   }

   @Override
   public World getWorld() {
      return this.getHandle().getMinecraftWorld().getWorld();
   }

   @Override
   public int getCenterChunkX() {
      return this.centerChunkX;
   }

   @Override
   public int getCenterChunkZ() {
      return this.centerChunkZ;
   }

   @Override
   public FluidData getFluidData(int x, int y, int z) {
      Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", x, y, z);
      return super.getFluidData(x, y, z);
   }
}
