// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator;

import com.mojang.logging.LogUtils;
import io.papermc.paper.block.fluid.FluidData;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import org.bukkit.craftbukkit.block.CraftBlockEntityState;
import net.minecraft.util.ProblemReporter;
import org.bukkit.event.entity.CreatureSpawnEvent;
import java.util.Collection;
import java.util.function.Consumer;
import org.bukkit.TreeType;
import java.util.Random;
import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.block.data.BlockData;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.core.Holder;
import org.bukkit.block.Biome;
import net.minecraft.core.BlockPos;
import org.bukkit.block.BlockState;
import org.bukkit.Location;
import java.util.Iterator;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.ProtoChunk;
import java.util.Objects;
import com.google.common.base.Preconditions;
import org.bukkit.World;
import java.util.ArrayList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.entity.Entity;
import java.util.List;
import org.bukkit.util.BoundingBox;
import net.minecraft.world.level.WorldGenLevel;
import java.lang.ref.WeakReference;
import org.slf4j.Logger;
import org.bukkit.generator.LimitedRegion;
import org.bukkit.craftbukkit.CraftRegionAccessor;

public class CraftLimitedRegion extends CraftRegionAccessor implements LimitedRegion
{
    private static final Logger LOGGER;
    private final WeakReference<WorldGenLevel> weakAccess;
    private final int centerChunkX;
    private final int centerChunkZ;
    private final int buffer = 16;
    private final BoundingBox region;
    boolean entitiesLoaded;
    private final List<Entity> entities;
    private final List<Entity> outsideEntities;
    
    public CraftLimitedRegion(final WorldGenLevel access, final ChunkPos center) {
        this.entitiesLoaded = false;
        this.entities = new ArrayList<Entity>();
        this.outsideEntities = new ArrayList<Entity>();
        this.weakAccess = new WeakReference<WorldGenLevel>(access);
        this.centerChunkX = center.x;
        this.centerChunkZ = center.z;
        final World world = access.getMinecraftWorld().getWorld();
        final int xCenter = this.centerChunkX << 4;
        final int zCenter = this.centerChunkZ << 4;
        final int xMin = xCenter - this.getBuffer();
        final int zMin = zCenter - this.getBuffer();
        final int xMax = xCenter + this.getBuffer() + 16;
        final int zMax = zCenter + this.getBuffer() + 16;
        this.region = new BoundingBox(xMin, world.getMinHeight(), zMin, xMax, world.getMaxHeight(), zMax);
    }
    
    @Override
    public WorldGenLevel getHandle() {
        final WorldGenLevel handle = this.weakAccess.get();
        Preconditions.checkState(handle != null, (Object)"GeneratorAccessSeed no longer present, are you using it in a different tick?");
        return handle;
    }
    
    public void loadEntities() {
        if (this.entitiesLoaded) {
            return;
        }
        final WorldGenLevel access = this.getHandle();
        Objects.requireNonNull(this);
        int x = -(16 >> 4);
        while (true) {
            final int n = x;
            Objects.requireNonNull(this);
            if (n > 16 >> 4) {
                break;
            }
            Objects.requireNonNull(this);
            int z = -(16 >> 4);
            while (true) {
                final int n2 = z;
                Objects.requireNonNull(this);
                if (n2 > 16 >> 4) {
                    break;
                }
                final ProtoChunk chunk = (ProtoChunk)access.getChunk(this.centerChunkX + x, this.centerChunkZ + z);
                for (final CompoundTag compound : chunk.getEntities()) {
                    EntityType.loadEntityRecursive(compound, access.getMinecraftWorld(), EntitySpawnReason.LOAD, entity -> {
                        if (this.region.contains(entity.getX(), entity.getY(), entity.getZ())) {
                            entity.generation = true;
                            this.entities.add(entity);
                        }
                        else {
                            this.outsideEntities.add(entity);
                        }
                        return entity;
                    });
                }
                ++z;
            }
            ++x;
        }
        this.entitiesLoaded = true;
    }
    
    public void saveEntities() {
        final WorldGenLevel access = this.getHandle();
        if (this.entitiesLoaded) {
            Objects.requireNonNull(this);
            int x = -(16 >> 4);
            while (true) {
                final int n = x;
                Objects.requireNonNull(this);
                if (n > 16 >> 4) {
                    break;
                }
                Objects.requireNonNull(this);
                int z = -(16 >> 4);
                while (true) {
                    final int n2 = z;
                    Objects.requireNonNull(this);
                    if (n2 > 16 >> 4) {
                        break;
                    }
                    final ProtoChunk chunk = (ProtoChunk)access.getChunk(this.centerChunkX + x, this.centerChunkZ + z);
                    chunk.getEntities().clear();
                    ++z;
                }
                ++x;
            }
        }
        for (final Entity entity : this.entities) {
            if (entity.isAlive()) {
                Preconditions.checkState(this.region.contains(entity.getX(), entity.getY(), entity.getZ()), "Entity %s is not in the region", entity);
                access.addFreshEntityWithPassengers(entity);
            }
        }
        for (final Entity entity : this.outsideEntities) {
            access.addFreshEntityWithPassengers(entity);
        }
    }
    
    public void breakLink() {
        this.weakAccess.clear();
    }
    
    @Override
    public int getBuffer() {
        Objects.requireNonNull(this);
        return 16;
    }
    
    @Override
    public boolean isInRegion(final Location location) {
        return this.region.contains(location.getX(), location.getY(), location.getZ());
    }
    
    @Override
    public boolean isInRegion(final int x, final int y, final int z) {
        return this.region.contains(x, y, z);
    }
    
    @Override
    public List<BlockState> getTileEntities() {
        final List<BlockState> blockStates = new ArrayList<BlockState>();
        Objects.requireNonNull(this);
        int x = -(16 >> 4);
        while (true) {
            final int n = x;
            Objects.requireNonNull(this);
            if (n > 16 >> 4) {
                break;
            }
            Objects.requireNonNull(this);
            int z = -(16 >> 4);
            while (true) {
                final int n2 = z;
                Objects.requireNonNull(this);
                if (n2 > 16 >> 4) {
                    break;
                }
                final ProtoChunk chunk = (ProtoChunk)this.getHandle().getChunk(this.centerChunkX + x, this.centerChunkZ + z);
                for (final BlockPos position : chunk.getBlockEntitiesPos()) {
                    blockStates.add(this.getBlockState(position.getX(), position.getY(), position.getZ()));
                }
                ++z;
            }
            ++x;
        }
        return blockStates;
    }
    
    @Override
    public Biome getBiome(final int x, final int y, final int z) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        return super.getBiome(x, y, z);
    }
    
    @Override
    public Biome getComputedBiome(final int x, final int y, final int z) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        return super.getComputedBiome(x, y, z);
    }
    
    @Override
    public void setBiome(final int x, final int y, final int z, final Holder<net.minecraft.world.level.biome.Biome> biomeBase) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        final ChunkAccess chunk = this.getHandle().getChunk(x >> 4, z >> 4, ChunkStatus.EMPTY);
        chunk.setBiome(x >> 2, y >> 2, z >> 2, biomeBase);
    }
    
    @Override
    public BlockState getBlockState(final int x, final int y, final int z) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        return super.getBlockState(x, y, z);
    }
    
    @Override
    public BlockData getBlockData(final int x, final int y, final int z) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        return super.getBlockData(x, y, z);
    }
    
    @Override
    public Material getType(final int x, final int y, final int z) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        return super.getType(x, y, z);
    }
    
    @Override
    public void setBlockData(final int x, final int y, final int z, final BlockData blockData) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        super.setBlockData(x, y, z, blockData);
    }
    
    @Override
    public int getHighestBlockYAt(final int x, final int z) {
        Preconditions.checkArgument(this.isInRegion(x, this.region.getCenter().getBlockY(), z), "Coordinates %s, %s are not in the region", x, z);
        return super.getHighestBlockYAt(x, z);
    }
    
    @Override
    public int getHighestBlockYAt(final Location location) {
        Preconditions.checkArgument(this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", (Object)location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return super.getHighestBlockYAt(location);
    }
    
    @Override
    public int getHighestBlockYAt(final int x, final int z, final HeightMap heightMap) {
        Preconditions.checkArgument(this.isInRegion(x, this.region.getCenter().getBlockY(), z), "Coordinates %s, %s are not in the region", x, z);
        return super.getHighestBlockYAt(x, z, heightMap);
    }
    
    @Override
    public int getHighestBlockYAt(final Location location, final HeightMap heightMap) {
        Preconditions.checkArgument(this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", (Object)location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return super.getHighestBlockYAt(location, heightMap);
    }
    
    @Override
    public boolean generateTree(final Location location, final Random random, final TreeType treeType) {
        Preconditions.checkArgument(this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", (Object)location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return super.generateTree(location, random, treeType);
    }
    
    @Override
    public boolean generateTree(final Location location, final Random random, final TreeType treeType, final Consumer<? super BlockState> consumer) {
        Preconditions.checkArgument(this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", (Object)location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return super.generateTree(location, random, treeType, consumer);
    }
    
    @Override
    public Collection<Entity> getNMSEntities() {
        this.loadEntities();
        return new ArrayList<Entity>(this.entities);
    }
    
    @Override
    public <T extends org.bukkit.entity.Entity> T spawn(final Location location, final Class<T> clazz, final Consumer<? super T> function, final CreatureSpawnEvent.SpawnReason reason) throws IllegalArgumentException {
        Preconditions.checkArgument(this.isInRegion(location), "Coordinates %s, %s, %s are not in the region", (Object)location.getBlockX(), location.getBlockY(), location.getBlockZ());
        return super.spawn(location, clazz, function, reason);
    }
    
    @Override
    public void addEntityToWorld(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        this.entities.add(entity);
    }
    
    @Override
    public void addEntityWithPassengers(final Entity entity, final CreatureSpawnEvent.SpawnReason reason) {
        this.entities.add(entity);
    }
    
    @Override
    public void setBlockState(final int x, final int y, final int z, final BlockState state) {
        final BlockPos pos = new BlockPos(x, y, z);
        if (!state.getBlockData().matches(this.getHandle().getBlockState(pos).createCraftBlockData())) {
            throw new IllegalArgumentException("BlockData does not match! Expected " + state.getBlockData().getAsString(false) + ", got " + this.getHandle().getBlockState(pos).createCraftBlockData().getAsString(false));
        }
        try (final ProblemReporter.ScopedCollector problemReporter = new ProblemReporter.ScopedCollector(() -> "CraftLimitedRegion@" + pos.toShortString(), CraftLimitedRegion.LOGGER)) {
            this.getHandle().getBlockEntity(pos).loadWithComponents(TagValueInput.create(problemReporter, this.getHandle().registryAccess(), ((CraftBlockEntityState)state).getSnapshotNBT()));
        }
    }
    
    @Override
    public void scheduleBlockUpdate(final int x, final int y, final int z) {
        final BlockPos position = new BlockPos(x, y, z);
        this.getHandle().scheduleTick(position, this.getHandle().getBlockState(position).getBlock(), 0);
    }
    
    @Override
    public void scheduleFluidUpdate(final int x, final int y, final int z) {
        final BlockPos position = new BlockPos(x, y, z);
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
    public FluidData getFluidData(final int x, final int y, final int z) {
        Preconditions.checkArgument(this.isInRegion(x, y, z), "Coordinates %s, %s, %s are not in the region", (Object)x, y, z);
        return super.getFluidData(x, y, z);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
