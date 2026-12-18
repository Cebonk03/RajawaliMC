// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.util.HashMap;
import gg.hoplite.silvera.structure.StructureBounds;
import org.bukkit.generator.structure.GeneratedStructure;
import java.util.Set;
import org.bukkit.boss.DragonBattle;
import java.util.function.Function;
import org.bukkit.util.BiomeSearchResult;
import java.util.Optional;
import org.bukkit.util.StructureSearchResult;
import org.jetbrains.annotations.Contract;
import org.bukkit.entity.SpawnCategory;
import java.nio.file.Path;
import java.io.File;
import org.bukkit.block.Biome;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.FallingBlock;
import org.bukkit.material.MaterialData;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.generator.BlockPopulator;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.ChunkGenerator;
import io.papermc.paper.raytracing.PositionedRayTraceConfigurationBuilder;
import org.bukkit.util.RayTraceResult;
import java.util.UUID;
import net.kyori.adventure.audience.Audience;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.function.Predicate;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Entity;
import java.util.List;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Arrow;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.Nullable;
import java.util.function.Consumer;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BoundingBox;
import java.util.Map;
import org.bukkit.plugin.Plugin;
import org.bukkit.entity.Player;
import java.util.Collection;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.generator.structure.Structure;
import io.papermc.paper.math.Position;
import net.kyori.adventure.audience.ForwardingAudience;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.metadata.Metadatable;
import org.bukkit.plugin.messaging.PluginMessageRecipient;
import org.bukkit.generator.WorldInfo;

public interface World extends RegionAccessor, WorldInfo, PluginMessageRecipient, Metadatable, PersistentDataHolder, Keyed, ForwardingAudience
{
    boolean isVoidDamageEnabled();
    
    void setVoidDamageEnabled(final boolean p0);
    
    float getVoidDamageAmount();
    
    void setVoidDamageAmount(final float p0);
    
    double getVoidDamageMinBuildHeightOffset();
    
    void setVoidDamageMinBuildHeightOffset(final double p0);
    
    int getEntityCount();
    
    int getTileEntityCount();
    
    int getTickableTileEntityCount();
    
    int getChunkCount();
    
    int getPlayerCount();
    
    boolean hasStructureAt(final Position p0, @NotNull final Structure p1);
    
    default boolean isPositionLoaded(final Position position) {
        return this.isChunkLoaded(position.blockX() >> 4, position.blockZ() >> 4);
    }
    
    @NotNull
    Block getBlockAt(final int p0, final int p1, final int p2);
    
    @NotNull
    default Block getBlockAt(@NotNull final Location location) {
        return this.getBlockAt(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    default Block getBlockAtKey(final long key) {
        final int x = Block.getBlockKeyX(key);
        final int y = Block.getBlockKeyY(key);
        final int z = Block.getBlockKeyZ(key);
        return this.getBlockAt(x, y, z);
    }
    
    @Deprecated(since = "1.18.1")
    @NotNull
    default Location getLocationAtKey(final long key) {
        final int x = Block.getBlockKeyX(key);
        final int y = Block.getBlockKeyY(key);
        final int z = Block.getBlockKeyZ(key);
        return new Location(this, x, y, z);
    }
    
    @NotNull
    default Block getHighestBlockAt(final int x, final int z) {
        return this.getBlockAt(x, this.getHighestBlockYAt(x, z), z);
    }
    
    @NotNull
    default Block getHighestBlockAt(@NotNull final Location location) {
        return this.getHighestBlockAt(location.getBlockX(), location.getBlockZ());
    }
    
    @NotNull
    default Block getHighestBlockAt(final int x, final int z, @NotNull final HeightMap heightMap) {
        return this.getBlockAt(x, this.getHighestBlockYAt(x, z, heightMap), z);
    }
    
    @NotNull
    default Block getHighestBlockAt(@NotNull final Location location, @NotNull final HeightMap heightMap) {
        return this.getHighestBlockAt(location.getBlockX(), location.getBlockZ(), heightMap);
    }
    
    @NotNull
    Chunk getChunkAt(final int p0, final int p1);
    
    @NotNull
    Chunk getChunkAt(final int p0, final int p1, final boolean p2);
    
    @NotNull
    default Chunk getChunkAt(@NotNull final Location location) {
        return this.getChunkAt(location.getBlockX() >> 4, location.getBlockZ() >> 4);
    }
    
    @NotNull
    Chunk getChunkAt(@NotNull final Block p0);
    
    @NotNull
    default Chunk getChunkAt(final long chunkKey) {
        return this.getChunkAt(chunkKey, true);
    }
    
    @NotNull
    default Chunk getChunkAt(final long chunkKey, final boolean generate) {
        return this.getChunkAt((int)chunkKey, (int)(chunkKey >> 32), generate);
    }
    
    default boolean isChunkGenerated(final long chunkKey) {
        return this.isChunkGenerated((int)chunkKey, (int)(chunkKey >> 32));
    }
    
    boolean isChunkLoaded(@NotNull final Chunk p0);
    
    @NotNull
    Chunk[] getLoadedChunks();
    
    void loadChunk(@NotNull final Chunk p0);
    
    boolean isChunkLoaded(final int p0, final int p1);
    
    boolean isChunkGenerated(final int p0, final int p1);
    
    @Deprecated(since = "1.14")
    boolean isChunkInUse(final int p0, final int p1);
    
    default void loadChunk(final int x, final int z) {
        this.loadChunk(x, z, true);
    }
    
    boolean loadChunk(final int p0, final int p1, final boolean p2);
    
    default boolean unloadChunk(@NotNull final Chunk chunk) {
        return this.unloadChunk(chunk.getX(), chunk.getZ());
    }
    
    default boolean unloadChunk(final int x, final int z) {
        return this.unloadChunk(x, z, true);
    }
    
    boolean unloadChunk(final int p0, final int p1, final boolean p2);
    
    boolean unloadChunkRequest(final int p0, final int p1);
    
    @Deprecated(since = "1.13", forRemoval = true)
    default boolean regenerateChunk(final int x, final int z) {
        throw new UnsupportedOperationException("Not supported in this Minecraft version! This is not a bug.");
    }
    
    boolean refreshChunk(final int p0, final int p1);
    
    @NotNull
    Collection<Player> getPlayersSeeingChunk(@NotNull final Chunk p0);
    
    @NotNull
    Collection<Player> getPlayersSeeingChunk(final int p0, final int p1);
    
    boolean isChunkForceLoaded(final int p0, final int p1);
    
    void setChunkForceLoaded(final int p0, final int p1, final boolean p2);
    
    @NotNull
    Collection<Chunk> getForceLoadedChunks();
    
    boolean addPluginChunkTicket(final int p0, final int p1, @NotNull final Plugin p2);
    
    boolean removePluginChunkTicket(final int p0, final int p1, @NotNull final Plugin p2);
    
    void removePluginChunkTickets(@NotNull final Plugin p0);
    
    @NotNull
    Collection<Plugin> getPluginChunkTickets(final int p0, final int p1);
    
    @NotNull
    Map<Plugin, Collection<Chunk>> getPluginChunkTickets();
    
    @NotNull
    Collection<Chunk> getIntersectingChunks(@NotNull final BoundingBox p0);
    
    @NotNull
    Item dropItemWithoutDispersion(@NotNull final Location p0, @NotNull final ItemStack p1);
    
    @NotNull
    Item dropItemWithoutDispersion(@NotNull final Location p0, @NotNull final ItemStack p1, @Nullable final Consumer<Item> p2);
    
    @NotNull
    default Item dropItem(@NotNull final Location location, @NotNull final ItemStack item) {
        return this.dropItem(location, item, null);
    }
    
    @NotNull
    Item dropItem(@NotNull final Location p0, @NotNull final ItemStack p1, @Nullable final Consumer<? super Item> p2);
    
    @NotNull
    default Item dropItemNaturally(@NotNull final Location location, @NotNull final ItemStack item) {
        return this.dropItemNaturally(location, item, null);
    }
    
    @NotNull
    Item dropItemNaturally(@NotNull final Location p0, @NotNull final ItemStack p1, @Nullable final Consumer<? super Item> p2);
    
    @NotNull
    default Arrow spawnArrow(@NotNull final Location location, @NotNull final Vector direction, final float speed, final float spread) {
        return this.spawnArrow(location, direction, speed, spread, Arrow.class);
    }
    
    @NotNull
     <T extends AbstractArrow> T spawnArrow(@NotNull final Location p0, @NotNull final Vector p1, final float p2, final float p3, @NotNull final Class<T> p4);
    
    @Deprecated(since = "1.21.6")
    boolean generateTree(@NotNull final Location p0, @NotNull final TreeType p1);
    
    @Deprecated(since = "1.17.1")
    boolean generateTree(@NotNull final Location p0, @NotNull final TreeType p1, @NotNull final BlockChangeDelegate p2);
    
    @NotNull
    LightningStrike strikeLightning(@NotNull final Location p0);
    
    @NotNull
    LightningStrike strikeLightningEffect(@NotNull final Location p0);
    
    @Nullable
    Location findLightningRod(@NotNull final Location p0);
    
    @Nullable
    Location findLightningTarget(@NotNull final Location p0);
    
    @NotNull
    List<Entity> getEntities();
    
    @NotNull
    List<LivingEntity> getLivingEntities();
    
    @Deprecated(since = "1.1")
    @NotNull
     <T extends Entity> Collection<T> getEntitiesByClass(@NotNull final Class<T>... p0);
    
    @NotNull
     <T extends Entity> Collection<T> getEntitiesByClass(@NotNull final Class<T> p0);
    
    @NotNull
    Collection<Entity> getEntitiesByClasses(@NotNull final Class<?>... p0);
    
    @NotNull
    default Collection<LivingEntity> getNearbyLivingEntities(@NotNull final Location loc, final double radius) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, loc, radius, radius, radius);
    }
    
    @NotNull
    default Collection<LivingEntity> getNearbyLivingEntities(@NotNull final Location loc, final double xzRadius, final double yRadius) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, loc, xzRadius, yRadius, xzRadius);
    }
    
    @NotNull
    default Collection<LivingEntity> getNearbyLivingEntities(@NotNull final Location loc, final double xRadius, final double yRadius, final double zRadius) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, loc, xRadius, yRadius, zRadius);
    }
    
    @NotNull
    default Collection<LivingEntity> getNearbyLivingEntities(@NotNull final Location loc, final double radius, @Nullable final Predicate<? super LivingEntity> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, loc, radius, radius, radius, predicate);
    }
    
    @NotNull
    default Collection<LivingEntity> getNearbyLivingEntities(@NotNull final Location loc, final double xzRadius, final double yRadius, @Nullable final Predicate<? super LivingEntity> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, loc, xzRadius, yRadius, xzRadius, predicate);
    }
    
    @NotNull
    default Collection<LivingEntity> getNearbyLivingEntities(@NotNull final Location loc, final double xRadius, final double yRadius, final double zRadius, @Nullable final Predicate<? super LivingEntity> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends LivingEntity>)LivingEntity.class, loc, xRadius, yRadius, zRadius, predicate);
    }
    
    @NotNull
    default Collection<Player> getNearbyPlayers(@NotNull final Location loc, final double radius) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, loc, radius, radius, radius);
    }
    
    @NotNull
    default Collection<Player> getNearbyPlayers(@NotNull final Location loc, final double xzRadius, final double yRadius) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, loc, xzRadius, yRadius, xzRadius);
    }
    
    @NotNull
    default Collection<Player> getNearbyPlayers(@NotNull final Location loc, final double xRadius, final double yRadius, final double zRadius) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, loc, xRadius, yRadius, zRadius);
    }
    
    @NotNull
    default Collection<Player> getNearbyPlayers(@NotNull final Location loc, final double radius, @Nullable final Predicate<? super Player> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, loc, radius, radius, radius, predicate);
    }
    
    @NotNull
    default Collection<Player> getNearbyPlayers(@NotNull final Location loc, final double xzRadius, final double yRadius, @Nullable final Predicate<? super Player> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, loc, xzRadius, yRadius, xzRadius, predicate);
    }
    
    @NotNull
    default Collection<Player> getNearbyPlayers(@NotNull final Location loc, final double xRadius, final double yRadius, final double zRadius, @Nullable final Predicate<? super Player> predicate) {
        return this.getNearbyEntitiesByType((Class<? extends Player>)Player.class, loc, xRadius, yRadius, zRadius, predicate);
    }
    
    @NotNull
    default <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, @NotNull final Location loc, final double radius) {
        return this.getNearbyEntitiesByType(clazz, loc, radius, radius, radius, (Predicate<? super T>)null);
    }
    
    @NotNull
    default <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, @NotNull final Location loc, final double xzRadius, final double yRadius) {
        return this.getNearbyEntitiesByType(clazz, loc, xzRadius, yRadius, xzRadius, (Predicate<? super T>)null);
    }
    
    @NotNull
    default <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, @NotNull final Location loc, final double xRadius, final double yRadius, final double zRadius) {
        return this.getNearbyEntitiesByType(clazz, loc, xRadius, yRadius, zRadius, (Predicate<? super T>)null);
    }
    
    @NotNull
    default <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, @NotNull final Location loc, final double radius, @Nullable final Predicate<? super T> predicate) {
        return this.getNearbyEntitiesByType(clazz, loc, radius, radius, radius, predicate);
    }
    
    @NotNull
    default <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, @NotNull final Location loc, final double xzRadius, final double yRadius, @Nullable final Predicate<? super T> predicate) {
        return this.getNearbyEntitiesByType(clazz, loc, xzRadius, yRadius, xzRadius, predicate);
    }
    
    @NotNull
    default <T extends Entity> Collection<T> getNearbyEntitiesByType(@Nullable final Class<? extends T> clazz, @NotNull final Location loc, final double xRadius, final double yRadius, final double zRadius, @Nullable final Predicate<? super T> predicate) {
        final List<T> nearby = new ArrayList<T>();
        for (final Entity entity : this.getNearbyEntities(loc, xRadius, yRadius, zRadius)) {
            if ((clazz == null || clazz.isInstance(entity)) && (predicate == null || predicate.test((Object)entity))) {
                nearby.add((T)entity);
            }
        }
        return nearby;
    }
    
    @Deprecated(since = "1.13.1")
    default void getChunkAtAsync(final int x, final int z, @NotNull final ChunkLoadCallback cb) {
        this.getChunkAtAsync(x, z, (Consumer<? super Chunk>)cb);
    }
    
    @Deprecated(since = "1.13.1")
    default void getChunkAtAsync(@NotNull final Location loc, @NotNull final ChunkLoadCallback cb) {
        this.getChunkAtAsync(loc.getBlockX() >> 4, loc.getBlockZ() >> 4, cb);
    }
    
    @Deprecated(since = "1.13.1")
    default void getChunkAtAsync(@NotNull final Block block, @NotNull final ChunkLoadCallback cb) {
        this.getChunkAtAsync(block.getX() >> 4, block.getZ() >> 4, cb);
    }
    
    default void getChunkAtAsync(final int x, final int z, @NotNull final Consumer<? super Chunk> cb) {
        this.getChunkAtAsync(x, z, true, cb);
    }
    
    default void getChunkAtAsync(final int x, final int z, final boolean gen, @NotNull final Consumer<? super Chunk> cb) {
        this.getChunkAtAsync(x, z, gen, false, cb);
    }
    
    void getChunkAtAsync(final int p0, final int p1, final boolean p2, final boolean p3, @NotNull final Consumer<? super Chunk> p4);
    
    void getChunksAtAsync(final int p0, final int p1, final int p2, final int p3, final boolean p4, @NotNull final Runnable p5);
    
    default void getChunkAtAsync(@NotNull final Location loc, @NotNull final Consumer<? super Chunk> cb) {
        this.getChunkAtAsync((int)Math.floor(loc.getX()) >> 4, (int)Math.floor(loc.getZ()) >> 4, true, cb);
    }
    
    default void getChunkAtAsync(@NotNull final Location loc, final boolean gen, @NotNull final Consumer<? super Chunk> cb) {
        this.getChunkAtAsync((int)Math.floor(loc.getX()) >> 4, (int)Math.floor(loc.getZ()) >> 4, gen, cb);
    }
    
    default void getChunkAtAsync(@NotNull final Block block, @NotNull final Consumer<? super Chunk> cb) {
        this.getChunkAtAsync(block.getX() >> 4, block.getZ() >> 4, true, cb);
    }
    
    default void getChunkAtAsync(@NotNull final Block block, final boolean gen, @NotNull final Consumer<? super Chunk> cb) {
        this.getChunkAtAsync(block.getX() >> 4, block.getZ() >> 4, gen, cb);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsync(@NotNull final Location loc) {
        return this.getChunkAtAsync((int)Math.floor(loc.getX()) >> 4, (int)Math.floor(loc.getZ()) >> 4, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsync(@NotNull final Location loc, final boolean gen) {
        return this.getChunkAtAsync((int)Math.floor(loc.getX()) >> 4, (int)Math.floor(loc.getZ()) >> 4, gen);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsync(@NotNull final Block block) {
        return this.getChunkAtAsync(block.getX() >> 4, block.getZ() >> 4, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsync(@NotNull final Block block, final boolean gen) {
        return this.getChunkAtAsync(block.getX() >> 4, block.getZ() >> 4, gen);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsync(final int x, final int z) {
        return this.getChunkAtAsync(x, z, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsync(final int x, final int z, final boolean gen) {
        return this.getChunkAtAsync(x, z, gen, false);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsyncUrgently(@NotNull final Location loc) {
        return this.getChunkAtAsync((int)Math.floor(loc.getX()) >> 4, (int)Math.floor(loc.getZ()) >> 4, true, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsyncUrgently(@NotNull final Location loc, final boolean gen) {
        return this.getChunkAtAsync((int)Math.floor(loc.getX()) >> 4, (int)Math.floor(loc.getZ()) >> 4, gen, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsyncUrgently(@NotNull final Block block) {
        return this.getChunkAtAsync(block.getX() >> 4, block.getZ() >> 4, true, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsyncUrgently(@NotNull final Block block, final boolean gen) {
        return this.getChunkAtAsync(block.getX() >> 4, block.getZ() >> 4, gen, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsyncUrgently(final int x, final int z) {
        return this.getChunkAtAsync(x, z, true, true);
    }
    
    @NotNull
    default CompletableFuture<Chunk> getChunkAtAsync(final int x, final int z, final boolean gen, final boolean urgent) {
        final CompletableFuture obj;
        final CompletableFuture<Chunk> ret = obj = new CompletableFuture();
        Objects.requireNonNull(obj);
        this.getChunkAtAsync(x, z, gen, urgent, obj::complete);
        return ret;
    }
    
    @NotNull
    List<Player> getPlayers();
    
    @NotNull
    default Iterable<? extends Audience> audiences() {
        return this.getPlayers();
    }
    
    @NotNull
    default Collection<Entity> getNearbyEntities(@NotNull final Location location, final double x, final double y, final double z) {
        return this.getNearbyEntities(location, x, y, z, null);
    }
    
    @Nullable
    Entity getEntity(@NotNull final UUID p0);
    
    @NotNull
    Collection<Entity> getNearbyEntities(@NotNull final Location p0, final double p1, final double p2, final double p3, @Nullable final Predicate<? super Entity> p4);
    
    @NotNull
    default Collection<Entity> getNearbyEntities(@NotNull final BoundingBox boundingBox) {
        return this.getNearbyEntities(boundingBox, null);
    }
    
    @NotNull
    Collection<Entity> getNearbyEntities(@NotNull final BoundingBox p0, @Nullable final Predicate<? super Entity> p1);
    
    @Nullable
    default RayTraceResult rayTraceEntities(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance) {
        return this.rayTraceEntities(start, direction, maxDistance, null);
    }
    
    @Nullable
    default RayTraceResult rayTraceEntities(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance, final double raySize) {
        return this.rayTraceEntities(start, direction, maxDistance, raySize, null);
    }
    
    @Nullable
    default RayTraceResult rayTraceEntities(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance, @Nullable final Predicate<? super Entity> filter) {
        return this.rayTraceEntities(start, direction, maxDistance, 0.0, filter);
    }
    
    @Nullable
    default RayTraceResult rayTraceEntities(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance, final double raySize, @Nullable final Predicate<? super Entity> filter) {
        return this.rayTraceEntities((Position)start, direction, maxDistance, raySize, filter);
    }
    
    @Nullable
    RayTraceResult rayTraceEntities(final Position p0, @NotNull final Vector p1, final double p2, final double p3, @Nullable final Predicate<? super Entity> p4);
    
    @Nullable
    default RayTraceResult rayTraceBlocks(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance) {
        return this.rayTraceBlocks(start, direction, maxDistance, FluidCollisionMode.NEVER);
    }
    
    @Nullable
    default RayTraceResult rayTraceBlocks(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance, @NotNull final FluidCollisionMode fluidCollisionMode) {
        return this.rayTraceBlocks(start, direction, maxDistance, fluidCollisionMode, false);
    }
    
    @Nullable
    default RayTraceResult rayTraceBlocks(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance, @NotNull final FluidCollisionMode fluidCollisionMode, final boolean ignorePassableBlocks) {
        return this.rayTraceBlocks(start, direction, maxDistance, fluidCollisionMode, ignorePassableBlocks, null);
    }
    
    @Nullable
    RayTraceResult rayTraceBlocks(final Position p0, @NotNull final Vector p1, final double p2, @NotNull final FluidCollisionMode p3, final boolean p4, @Nullable final Predicate<? super Block> p5);
    
    @Nullable
    default RayTraceResult rayTrace(@NotNull final Location start, @NotNull final Vector direction, final double maxDistance, @NotNull final FluidCollisionMode fluidCollisionMode, final boolean ignorePassableBlocks, final double raySize, @Nullable final Predicate<? super Entity> filter) {
        return this.rayTrace(start, direction, maxDistance, fluidCollisionMode, ignorePassableBlocks, raySize, filter, null);
    }
    
    @Nullable
    RayTraceResult rayTrace(final Position p0, @NotNull final Vector p1, final double p2, @NotNull final FluidCollisionMode p3, final boolean p4, final double p5, @Nullable final Predicate<? super Entity> p6, @Nullable final Predicate<? super Block> p7);
    
    @Nullable
    RayTraceResult rayTrace(@NotNull final Consumer<PositionedRayTraceConfigurationBuilder> p0);
    
    @NotNull
    Location getSpawnLocation();
    
    boolean setSpawnLocation(@NotNull final Location p0);
    
    boolean setSpawnLocation(final int p0, final int p1, final int p2, final float p3);
    
    default boolean setSpawnLocation(final int x, final int y, final int z) {
        return this.setSpawnLocation(x, y, z, 0.0f);
    }
    
    long getTime();
    
    void setTime(final long p0);
    
    long getFullTime();
    
    void setFullTime(final long p0);
    
    boolean isDayTime();
    
    long getGameTime();
    
    boolean hasStorm();
    
    void setStorm(final boolean p0);
    
    int getWeatherDuration();
    
    void setWeatherDuration(final int p0);
    
    boolean isThundering();
    
    void setThundering(final boolean p0);
    
    int getThunderDuration();
    
    void setThunderDuration(final int p0);
    
    boolean isClearWeather();
    
    void setClearWeatherDuration(final int p0);
    
    int getClearWeatherDuration();
    
    default boolean createExplosion(final double x, final double y, final double z, final float power) {
        return this.createExplosion(x, y, z, power, false, true);
    }
    
    default boolean createExplosion(final double x, final double y, final double z, final float power, final boolean setFire) {
        return this.createExplosion(x, y, z, power, setFire, true);
    }
    
    default boolean createExplosion(final double x, final double y, final double z, final float power, final boolean setFire, final boolean breakBlocks) {
        return this.createExplosion(x, y, z, power, setFire, breakBlocks, null);
    }
    
    boolean createExplosion(final double p0, final double p1, final double p2, final float p3, final boolean p4, final boolean p5, @Nullable final Entity p6);
    
    default boolean createExplosion(@NotNull final Location loc, final float power) {
        return this.createExplosion(loc, power, false);
    }
    
    default boolean createExplosion(@NotNull final Location loc, final float power, final boolean setFire) {
        return this.createExplosion(loc, power, setFire, true);
    }
    
    boolean createExplosion(@Nullable final Entity p0, @NotNull final Location p1, final float p2, final boolean p3, final boolean p4, final boolean p5);
    
    default boolean createExplosion(@Nullable final Entity source, @NotNull final Location loc, final float power, final boolean setFire, final boolean breakBlocks) {
        return this.createExplosion(source, loc, power, setFire, breakBlocks, true);
    }
    
    default boolean createExplosion(@Nullable final Entity source, @NotNull final Location loc, final float power, final boolean setFire) {
        return this.createExplosion(source, loc, power, setFire, true);
    }
    
    default boolean createExplosion(@Nullable final Entity source, @NotNull final Location loc, final float power) {
        return this.createExplosion(source, loc, power, true, true);
    }
    
    default boolean createExplosion(@NotNull final Entity source, final float power, final boolean setFire, final boolean breakBlocks) {
        return this.createExplosion(source, source.getLocation(), power, setFire, breakBlocks);
    }
    
    default boolean createExplosion(@NotNull final Entity source, final float power, final boolean setFire) {
        return this.createExplosion(source, source.getLocation(), power, setFire, true);
    }
    
    default boolean createExplosion(@NotNull final Entity source, final float power) {
        return this.createExplosion(source, source.getLocation(), power, true, true);
    }
    
    default boolean createExplosion(@NotNull final Location loc, final float power, final boolean setFire, final boolean breakBlocks) {
        return this.createExplosion(loc, power, setFire, breakBlocks, null);
    }
    
    boolean createExplosion(@NotNull final Location p0, final float p1, final boolean p2, final boolean p3, @Nullable final Entity p4);
    
    @Deprecated(since = "1.21.9")
    boolean getPVP();
    
    @Deprecated(since = "1.21.9")
    void setPVP(final boolean p0);
    
    @Nullable
    ChunkGenerator getGenerator();
    
    @Nullable
    BiomeProvider getBiomeProvider();
    
    default void save() {
        this.save(false);
    }
    
    void save(final boolean p0);
    
    @NotNull
    List<BlockPopulator> getPopulators();
    
    @NotNull
     <T extends LivingEntity> T spawn(@NotNull final Location p0, @NotNull final Class<T> p1, @NotNull final CreatureSpawnEvent.SpawnReason p2, final boolean p3, @Nullable final Consumer<? super T> p4) throws IllegalArgumentException;
    
    @Deprecated(since = "1.20.2", forRemoval = true)
    @NotNull
    FallingBlock spawnFallingBlock(@NotNull final Location p0, @NotNull final MaterialData p1) throws IllegalArgumentException;
    
    @NotNull
    @ApiStatus.Obsolete(since = "1.20.2")
    @Deprecated
    FallingBlock spawnFallingBlock(@NotNull final Location p0, @NotNull final BlockData p1) throws IllegalArgumentException;
    
    @Deprecated(since = "1.7.5", forRemoval = true)
    @NotNull
    FallingBlock spawnFallingBlock(@NotNull final Location p0, @NotNull final Material p1, final byte p2) throws IllegalArgumentException;
    
    default void playEffect(@NotNull final Location location, @NotNull final Effect effect, final int data) {
        this.playEffect(location, effect, data, 64);
    }
    
    void playEffect(@NotNull final Location p0, @NotNull final Effect p1, final int p2, final int p3);
    
    default <T> void playEffect(@NotNull final Location location, @NotNull final Effect effect, @Nullable final T data) {
        this.playEffect(location, effect, data, 64);
    }
    
     <T> void playEffect(@NotNull final Location p0, @NotNull final Effect p1, @Nullable final T p2, final int p3);
    
    @NotNull
    ChunkSnapshot getEmptyChunkSnapshot(final int p0, final int p1, final boolean p2, final boolean p3);
    
    void setSpawnFlags(final boolean p0, final boolean p1);
    
    boolean getAllowAnimals();
    
    boolean getAllowMonsters();
    
    @Deprecated(since = "1.15")
    @NotNull
    default Biome getBiome(final int x, final int z) {
        return this.getBiome(x, 0, z);
    }
    
    @Deprecated(since = "1.15")
    void setBiome(final int p0, final int p1, @NotNull final Biome p2);
    
    @Deprecated(since = "1.15")
    default double getTemperature(final int x, final int z) {
        return this.getTemperature(x, 0, z);
    }
    
    double getTemperature(final int p0, final int p1, final int p2);
    
    @Deprecated(since = "1.15")
    default double getHumidity(final int x, final int z) {
        return this.getHumidity(x, 0, z);
    }
    
    double getHumidity(final int p0, final int p1, final int p2);
    
    int getLogicalHeight();
    
    @Deprecated(since = "1.21.11")
    boolean isNatural();
    
    @ApiStatus.Obsolete(since = "1.21.11")
    @Deprecated
    boolean isBedWorks();
    
    boolean hasSkyLight();
    
    boolean hasCeiling();
    
    boolean isPiglinSafe();
    
    boolean isRespawnAnchorWorks();
    
    boolean hasRaids();
    
    @Deprecated(since = "1.21.11")
    boolean isUltraWarm();
    
    int getSeaLevel();
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    default boolean getKeepSpawnInMemory() {
        return false;
    }
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    default void setKeepSpawnInMemory(final boolean keepLoaded) {
    }
    
    boolean isAutoSave();
    
    void setAutoSave(final boolean p0);
    
    void setDifficulty(@NotNull final Difficulty p0);
    
    @NotNull
    Difficulty getDifficulty();
    
    int getViewDistance();
    
    int getSimulationDistance();
    
    @NotNull
    default File getWorldFolder() {
        return this.getWorldPath().toFile();
    }
    
    @NotNull
    Path getWorldPath();
    
    @Deprecated(since = "1.16.1")
    @Nullable
    WorldType getWorldType();
    
    boolean canGenerateStructures();
    
    boolean hasBonusChest();
    
    boolean isHardcore();
    
    void setHardcore(final boolean p0);
    
    @Deprecated(since = "1.18.1")
    default long getTicksPerAnimalSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default void setTicksPerAnimalSpawns(final int ticksPerAnimalSpawns) {
        this.setTicksPerSpawns(SpawnCategory.ANIMAL, ticksPerAnimalSpawns);
    }
    
    @Deprecated(since = "1.18.1")
    default long getTicksPerMonsterSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.MONSTER);
    }
    
    @Deprecated(since = "1.18.1")
    default void setTicksPerMonsterSpawns(final int ticksPerMonsterSpawns) {
        this.setTicksPerSpawns(SpawnCategory.MONSTER, ticksPerMonsterSpawns);
    }
    
    @Deprecated(since = "1.18.1")
    default long getTicksPerWaterSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.WATER_ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default void setTicksPerWaterSpawns(final int ticksPerWaterSpawns) {
        this.setTicksPerSpawns(SpawnCategory.WATER_ANIMAL, ticksPerWaterSpawns);
    }
    
    @Deprecated(since = "1.18.1")
    default long getTicksPerWaterAmbientSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.WATER_AMBIENT);
    }
    
    @Deprecated(since = "1.18.1")
    default void setTicksPerWaterAmbientSpawns(final int ticksPerWaterAmbientSpawns) {
        this.setTicksPerSpawns(SpawnCategory.WATER_AMBIENT, ticksPerWaterAmbientSpawns);
    }
    
    @Deprecated(since = "1.18.1")
    default long getTicksPerWaterUndergroundCreatureSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.WATER_UNDERGROUND_CREATURE);
    }
    
    @Deprecated(since = "1.18.1")
    default void setTicksPerWaterUndergroundCreatureSpawns(final int ticksPerWaterUndergroundCreatureSpawns) {
        this.setTicksPerSpawns(SpawnCategory.WATER_UNDERGROUND_CREATURE, ticksPerWaterUndergroundCreatureSpawns);
    }
    
    @Deprecated(since = "1.18.1")
    default long getTicksPerAmbientSpawns() {
        return this.getTicksPerSpawns(SpawnCategory.AMBIENT);
    }
    
    @Deprecated(since = "1.18.1")
    default void setTicksPerAmbientSpawns(final int ticksPerAmbientSpawns) {
        this.setTicksPerSpawns(SpawnCategory.AMBIENT, ticksPerAmbientSpawns);
    }
    
    long getTicksPerSpawns(@NotNull final SpawnCategory p0);
    
    void setTicksPerSpawns(@NotNull final SpawnCategory p0, final int p1);
    
    @Deprecated(since = "1.18.1")
    default int getMonsterSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.MONSTER);
    }
    
    @Deprecated(since = "1.18.1")
    default void setMonsterSpawnLimit(final int limit) {
        this.setSpawnLimit(SpawnCategory.MONSTER, limit);
    }
    
    @Deprecated(since = "1.18.1")
    default int getAnimalSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default void setAnimalSpawnLimit(final int limit) {
        this.setSpawnLimit(SpawnCategory.ANIMAL, limit);
    }
    
    @Deprecated(since = "1.18.1")
    default int getWaterAnimalSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.WATER_ANIMAL);
    }
    
    @Deprecated(since = "1.18.1")
    default void setWaterAnimalSpawnLimit(final int limit) {
        this.setSpawnLimit(SpawnCategory.WATER_ANIMAL, limit);
    }
    
    @Deprecated(since = "1.18.1")
    default int getWaterUndergroundCreatureSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.WATER_UNDERGROUND_CREATURE);
    }
    
    @Deprecated(since = "1.18.1")
    default void setWaterUndergroundCreatureSpawnLimit(final int limit) {
        this.setSpawnLimit(SpawnCategory.WATER_UNDERGROUND_CREATURE, limit);
    }
    
    @Deprecated(since = "1.18.1")
    default int getWaterAmbientSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.WATER_AMBIENT);
    }
    
    @Deprecated(since = "1.18.1")
    default void setWaterAmbientSpawnLimit(final int limit) {
        this.setSpawnLimit(SpawnCategory.WATER_AMBIENT, limit);
    }
    
    @Deprecated(since = "1.18.1")
    default int getAmbientSpawnLimit() {
        return this.getSpawnLimit(SpawnCategory.AMBIENT);
    }
    
    @Deprecated(since = "1.18.1")
    default void setAmbientSpawnLimit(final int limit) {
        this.setSpawnLimit(SpawnCategory.AMBIENT, limit);
    }
    
    int getSpawnLimit(@NotNull final SpawnCategory p0);
    
    void setSpawnLimit(@NotNull final SpawnCategory p0, final int p1);
    
    default void playNote(@NotNull final Location loc, @NotNull final Instrument instrument, @NotNull final Note note) {
        this.playSound(loc, instrument.getSound(), SoundCategory.RECORDS, 3.0f, note.getPitch());
    }
    
    default void playSound(@NotNull final Location location, @NotNull final Sound sound, final float volume, final float pitch) {
        this.playSound(location, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    default void playSound(@NotNull final Location location, @NotNull final String sound, final float volume, final float pitch) {
        this.playSound(location, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    void playSound(@NotNull final Location p0, @NotNull final Sound p1, @NotNull final SoundCategory p2, final float p3, final float p4);
    
    void playSound(@NotNull final Location p0, @NotNull final String p1, @NotNull final SoundCategory p2, final float p3, final float p4);
    
    void playSound(@NotNull final Location p0, @NotNull final Sound p1, @NotNull final SoundCategory p2, final float p3, final float p4, final long p5);
    
    void playSound(@NotNull final Location p0, @NotNull final String p1, @NotNull final SoundCategory p2, final float p3, final float p4, final long p5);
    
    default void playSound(@NotNull final Entity entity, @NotNull final Sound sound, final float volume, final float pitch) {
        this.playSound(entity, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    default void playSound(@NotNull final Entity entity, @NotNull final String sound, final float volume, final float pitch) {
        this.playSound(entity, sound, SoundCategory.MASTER, volume, pitch);
    }
    
    void playSound(@NotNull final Entity p0, @NotNull final Sound p1, @NotNull final SoundCategory p2, final float p3, final float p4);
    
    void playSound(@NotNull final Entity p0, @NotNull final String p1, @NotNull final SoundCategory p2, final float p3, final float p4);
    
    void playSound(@NotNull final Entity p0, @NotNull final Sound p1, @NotNull final SoundCategory p2, final float p3, final float p4, final long p5);
    
    void playSound(@NotNull final Entity p0, @NotNull final String p1, @NotNull final SoundCategory p2, final float p3, final float p4, final long p5);
    
    @NotNull
    String[] getGameRules();
    
    @Deprecated(since = "1.21.11", forRemoval = true)
    @Contract("null -> null; !null -> !null")
    @Nullable
    String getGameRuleValue(@Nullable final String p0);
    
    @Deprecated(since = "1.13", forRemoval = true)
    boolean setGameRuleValue(@NotNull final String p0, @NotNull final String p1);
    
    boolean isGameRule(@NotNull final String p0);
    
    @Nullable
     <T> T getGameRuleValue(@NotNull final GameRule<T> p0);
    
    @Nullable
     <T> T getGameRuleDefault(@NotNull final GameRule<T> p0);
    
     <T> boolean setGameRule(@NotNull final GameRule<T> p0, @NotNull final T p1);
    
    @NotNull
    WorldBorder getWorldBorder();
    
    default void spawnParticle(@NotNull final Particle particle, @NotNull final Location location, final int count) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count);
    }
    
    default void spawnParticle(@NotNull final Particle particle, final double x, final double y, final double z, final int count) {
        this.spawnParticle(particle, x, y, z, count, (Object)null);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, @NotNull final Location location, final int count, @Nullable final T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, data);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, final double x, final double y, final double z, final int count, @Nullable final T data) {
        this.spawnParticle(particle, x, y, z, count, 0.0, 0.0, 0.0, data);
    }
    
    default void spawnParticle(@NotNull final Particle particle, @NotNull final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ);
    }
    
    default void spawnParticle(@NotNull final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, (Object)null);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, @NotNull final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, @Nullable final T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, data);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, @Nullable final T data) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, 1.0, data);
    }
    
    default void spawnParticle(@NotNull final Particle particle, @NotNull final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra);
    }
    
    default void spawnParticle(@NotNull final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra) {
        this.spawnParticle(particle, x, y, z, count, offsetX, offsetY, offsetZ, extra, (Object)null);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, @NotNull final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, @Nullable final T data) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra, data);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, @Nullable final T data) {
        this.spawnParticle(particle, null, null, x, y, z, count, offsetX, offsetY, offsetZ, extra, data, true);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, @Nullable final List<Player> receivers, @NotNull final Player source, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, @Nullable final T data) {
        this.spawnParticle(particle, receivers, source, x, y, z, count, offsetX, offsetY, offsetZ, extra, data, true);
    }
    
     <T> void spawnParticle(@NotNull final Particle p0, @Nullable final List<Player> p1, @Nullable final Player p2, final double p3, final double p4, final double p5, final int p6, final double p7, final double p8, final double p9, final double p10, @Nullable final T p11, final boolean p12);
    
    default <T> void spawnParticle(@NotNull final Particle particle, @NotNull final Location location, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, @Nullable final T data, final boolean force) {
        this.spawnParticle(particle, location.getX(), location.getY(), location.getZ(), count, offsetX, offsetY, offsetZ, extra, data, force);
    }
    
    default <T> void spawnParticle(@NotNull final Particle particle, final double x, final double y, final double z, final int count, final double offsetX, final double offsetY, final double offsetZ, final double extra, @Nullable final T data, final boolean force) {
        this.spawnParticle(particle, null, null, x, y, z, count, offsetX, offsetY, offsetZ, extra, data, force);
    }
    
    @Deprecated(since = "1.19")
    @Nullable
    Location locateNearestStructure(@NotNull final Location p0, @NotNull final StructureType p1, final int p2, final boolean p3);
    
    @Nullable
    StructureSearchResult locateNearestStructure(@NotNull final Location p0, @NotNull final org.bukkit.generator.structure.StructureType p1, final int p2, final boolean p3);
    
    @Nullable
    StructureSearchResult locateNearestStructure(@NotNull final Location p0, @NotNull final Structure p1, final int p2, final boolean p3);
    
    @Deprecated
    @Nullable
    default Location locateNearestBiome(@NotNull final Location origin, @NotNull final Biome biome, final int radius) {
        return Optional.ofNullable(this.locateNearestBiome(origin, radius, 8, 8, biome)).map((Function<? super BiomeSearchResult, ? extends Location>)BiomeSearchResult::getLocation).orElse(null);
    }
    
    @Deprecated
    @Nullable
    default Location locateNearestBiome(@NotNull final Location origin, @NotNull final Biome biome, final int radius, final int step) {
        return Optional.ofNullable(this.locateNearestBiome(origin, radius, step, step, biome)).map((Function<? super BiomeSearchResult, ? extends Location>)BiomeSearchResult::getLocation).orElse(null);
    }
    
    double getCoordinateScale();
    
    boolean isFixedTime();
    
    @NotNull
    Collection<Material> getInfiniburn();
    
    void sendGameEvent(@Nullable final Entity p0, @NotNull final GameEvent p1, @NotNull final Vector p2);
    
    @Deprecated
    @NotNull
    Spigot spigot();
    
    @Nullable
    default BiomeSearchResult locateNearestBiome(@NotNull final Location origin, final int radius, @NotNull final Biome... biomes) {
        return this.locateNearestBiome(origin, radius, 32, 64, biomes);
    }
    
    @Nullable
    BiomeSearchResult locateNearestBiome(@NotNull final Location p0, final int p1, final int p2, final int p3, @NotNull final Biome... p4);
    
    @Nullable
    Raid locateNearestRaid(@NotNull final Location p0, final int p1);
    
    @Nullable
    Raid getRaid(final int p0);
    
    @NotNull
    List<Raid> getRaids();
    
    @Nullable
    DragonBattle getEnderDragonBattle();
    
    @NotNull
    Set<FeatureFlag> getFeatureFlags();
    
    void setViewDistance(final int p0);
    
    void setSimulationDistance(final int p0);
    
    @Deprecated
    default int getNoTickViewDistance() {
        return this.getViewDistance();
    }
    
    @Deprecated
    default void setNoTickViewDistance(final int viewDistance) {
        this.setViewDistance(viewDistance);
    }
    
    int getSendViewDistance();
    
    void setSendViewDistance(final int p0);
    
    @NotNull
    Collection<GeneratedStructure> getStructures(final int p0, final int p1);
    
    @NotNull
    Collection<GeneratedStructure> getStructures(final int p0, final int p1, @NotNull final Structure p2);
    
    @NotNull
    StructureBounds placeMineshaft(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeStronghold(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeAncientCity(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeAmethyst(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeMonsterRoom(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeBastion(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeFortress(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeNetherFossil(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeRuinedPortalNether(@NotNull final Location p0);
    
    @NotNull
    StructureBounds placeOceanMonument(@NotNull final Location p0);
    
    @Deprecated(since = "1.13.1")
    public interface ChunkLoadCallback extends Consumer<Chunk>
    {
        void onLoad(@NotNull final Chunk p0);
        
        default void accept(@NotNull final Chunk chunk) {
            this.onLoad(chunk);
        }
    }
    
    @Deprecated(forRemoval = true)
    public static class Spigot
    {
        @Deprecated(since = "1.20.4")
        @NotNull
        public LightningStrike strikeLightning(@NotNull final Location loc, final boolean isSilent) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
        
        @Deprecated(since = "1.20.4")
        @NotNull
        public LightningStrike strikeLightningEffect(@NotNull final Location loc, final boolean isSilent) {
            throw new UnsupportedOperationException("Not supported yet.");
        }
    }
    
    public enum Environment
    {
        NORMAL(0), 
        NETHER(-1), 
        THE_END(1), 
        CUSTOM(-999);
        
        private final int id;
        private static final Map<Integer, Environment> lookup;
        
        private Environment(final int id) {
            this.id = id;
        }
        
        @ApiStatus.Internal
        public int getId() {
            return this.id;
        }
        
        @ApiStatus.Internal
        @Nullable
        public static Environment getEnvironment(final int id) {
            return Environment.lookup.get(id);
        }
        
        static {
            lookup = new HashMap<Integer, Environment>();
            for (final Environment env : values()) {
                Environment.lookup.put(env.getId(), env);
            }
        }
    }
}
