// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.util.BoundingBox;
import io.papermc.paper.world.MoonPhase;
import com.google.common.base.Preconditions;
import org.bukkit.event.entity.CreatureSpawnEvent;
import java.util.Collection;
import org.bukkit.entity.LivingEntity;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;
import java.util.Random;
import org.bukkit.block.data.BlockData;
import io.papermc.paper.math.Position;
import io.papermc.paper.block.fluid.FluidData;
import org.bukkit.block.BlockState;
import org.bukkit.block.Biome;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.world.flag.FeatureFlagSetHolder;

public interface RegionAccessor extends Keyed, FeatureFlagSetHolder
{
    @NotNull
    default Biome getBiome(@NotNull final Location location) {
        return this.getBiome(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    @NotNull
    Biome getBiome(final int p0, final int p1, final int p2);
    
    @NotNull
    Biome getComputedBiome(final int p0, final int p1, final int p2);
    
    default void setBiome(@NotNull final Location location, @NotNull final Biome biome) {
        this.setBiome(location.getBlockX(), location.getBlockY(), location.getBlockZ(), biome);
    }
    
    void setBiome(final int p0, final int p1, final int p2, @NotNull final Biome p3);
    
    @NotNull
    default BlockState getBlockState(@NotNull final Location location) {
        return this.getBlockState(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    @NotNull
    BlockState getBlockState(final int p0, final int p1, final int p2);
    
    @NotNull
    FluidData getFluidData(final int p0, final int p1, final int p2);
    
    @NotNull
    default FluidData getFluidData(@NotNull final Position position) {
        return this.getFluidData(position.blockX(), position.blockY(), position.blockZ());
    }
    
    @NotNull
    default FluidData getFluidData(@NotNull final Location location) {
        return this.getFluidData(location.blockX(), location.blockY(), location.blockZ());
    }
    
    @NotNull
    default BlockData getBlockData(@NotNull final Location location) {
        return this.getBlockData(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    @NotNull
    BlockData getBlockData(final int p0, final int p1, final int p2);
    
    @NotNull
    default Material getType(@NotNull final Location location) {
        return this.getType(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    @NotNull
    Material getType(final int p0, final int p1, final int p2);
    
    default void setBlockData(@NotNull final Location location, @NotNull final BlockData blockData) {
        this.setBlockData(location.getBlockX(), location.getBlockY(), location.getBlockZ(), blockData);
    }
    
    void setBlockData(final int p0, final int p1, final int p2, @NotNull final BlockData p3);
    
    default void setType(@NotNull final Location location, @NotNull final Material material) {
        this.setType(location.getBlockX(), location.getBlockY(), location.getBlockZ(), material);
    }
    
    default void setType(final int x, final int y, final int z, @NotNull final Material material) {
        this.setBlockData(x, y, z, material.createBlockData());
    }
    
    boolean generateTree(@NotNull final Location p0, @NotNull final Random p1, @NotNull final TreeType p2);
    
    boolean generateTree(@NotNull final Location p0, @NotNull final Random p1, @NotNull final TreeType p2, @Nullable final Consumer<? super BlockState> p3);
    
    boolean generateTree(@NotNull final Location p0, @NotNull final Random p1, @NotNull final TreeType p2, @Nullable final Predicate<? super BlockState> p3);
    
    @NotNull
    default Entity spawnEntity(@NotNull final Location location, @NotNull final EntityType type) {
        return this.spawn(location, type.getEntityClass());
    }
    
    @NotNull
    Entity spawnEntity(@NotNull final Location p0, @NotNull final EntityType p1, final boolean p2);
    
    @NotNull
    List<Entity> getEntities();
    
    @NotNull
    List<LivingEntity> getLivingEntities();
    
    @NotNull
     <T extends Entity> Collection<T> getEntitiesByClass(@NotNull final Class<T> p0);
    
    @NotNull
    Collection<Entity> getEntitiesByClasses(@NotNull final Class<?>... p0);
    
    @NotNull
     <T extends Entity> T createEntity(@NotNull final Location p0, @NotNull final Class<T> p1);
    
    @NotNull
    default <T extends Entity> T spawn(@NotNull final Location location, @NotNull final Class<T> clazz) throws IllegalArgumentException {
        return this.spawn(location, clazz, null, CreatureSpawnEvent.SpawnReason.CUSTOM);
    }
    
    @NotNull
    default <T extends Entity> T spawn(@NotNull final Location location, @NotNull final Class<T> clazz, @Nullable final Consumer<? super T> function) throws IllegalArgumentException {
        return this.spawn(location, clazz, CreatureSpawnEvent.SpawnReason.CUSTOM, function);
    }
    
    @NotNull
    default <T extends Entity> T spawn(@NotNull final Location location, @NotNull final Class<T> clazz, final CreatureSpawnEvent.SpawnReason reason) throws IllegalArgumentException {
        return this.spawn(location, clazz, reason, null);
    }
    
    @NotNull
    default <T extends Entity> T spawn(@NotNull final Location location, @NotNull final Class<T> clazz, final CreatureSpawnEvent.SpawnReason reason, @Nullable final Consumer<? super T> function) throws IllegalArgumentException {
        return this.spawn(location, clazz, function, reason);
    }
    
    @NotNull
    default Entity spawnEntity(@NotNull final Location loc, @NotNull final EntityType type, final CreatureSpawnEvent.SpawnReason reason) {
        Preconditions.checkArgument(type.getEntityClass() != null, "%s is not a valid EntityType, must have an entity class", type);
        return this.spawn(loc, type.getEntityClass(), reason, null);
    }
    
    @NotNull
    default Entity spawnEntity(@NotNull final Location loc, @NotNull final EntityType type, final CreatureSpawnEvent.SpawnReason reason, @Nullable final Consumer<? super Entity> function) {
        Preconditions.checkArgument(type.getEntityClass() != null, "%s is not a valid EntityType, must have an entity class", type);
        return this.spawn(loc, type.getEntityClass(), reason, function);
    }
    
    @NotNull
     <T extends Entity> T spawn(@NotNull final Location p0, @NotNull final Class<T> p1, @Nullable final Consumer<? super T> p2, final CreatureSpawnEvent.SpawnReason p3) throws IllegalArgumentException;
    
    @NotNull
     <T extends Entity> T spawn(@NotNull final Location p0, @NotNull final Class<T> p1, final boolean p2, @Nullable final Consumer<? super T> p3) throws IllegalArgumentException;
    
    int getHighestBlockYAt(final int p0, final int p1);
    
    int getHighestBlockYAt(@NotNull final Location p0);
    
    int getHighestBlockYAt(final int p0, final int p1, @NotNull final HeightMap p2);
    
    int getHighestBlockYAt(@NotNull final Location p0, @NotNull final HeightMap p1);
    
    @NotNull
     <T extends Entity> T addEntity(@NotNull final T p0);
    
    @NotNull
    MoonPhase getMoonPhase();
    
    @NotNull
    NamespacedKey getKey();
    
    boolean lineOfSightExists(@NotNull final Location p0, @NotNull final Location p1);
    
    boolean hasCollisionsIn(@NotNull final BoundingBox p0);
}
