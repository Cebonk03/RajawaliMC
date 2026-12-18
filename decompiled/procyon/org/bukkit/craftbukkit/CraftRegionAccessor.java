// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import io.papermc.paper.world.flag.PaperFeatureFlagProviderImpl;
import org.bukkit.FeatureFlag;
import java.util.Set;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.BoundingBox;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import io.papermc.paper.world.MoonPhase;
import io.papermc.paper.world.flag.FeatureDependant;
import org.bukkit.craftbukkit.entity.CraftEntityTypes;
import org.bukkit.potion.PotionType;
import org.bukkit.entity.TippedArrow;
import org.bukkit.entity.SizedFireball;
import org.bukkit.entity.minecart.RideableMinecart;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.SplashPotion;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Cow;
import org.bukkit.entity.AbstractCow;
import org.bukkit.entity.Horse;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.AbstractArrow;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import org.bukkit.craftbukkit.entity.CraftEntity;
import java.util.Collection;
import org.bukkit.entity.LivingEntity;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.bukkit.craftbukkit.util.BlockStateListPopulator;
import java.util.function.Predicate;
import java.util.function.Consumer;
import net.minecraft.util.RandomSource;
import org.bukkit.craftbukkit.util.RandomSourceWrapper;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.TreeType;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.HeightMap;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.Material;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import io.papermc.paper.block.fluid.PaperFluidData;
import io.papermc.paper.block.fluid.FluidData;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.BlockState;
import net.minecraft.core.Holder;
import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.block.Biome;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.WorldGenLevel;
import org.bukkit.RegionAccessor;

public abstract class CraftRegionAccessor implements RegionAccessor
{
    public abstract WorldGenLevel getHandle();
    
    public boolean isNormalWorld() {
        return this.getHandle() instanceof ServerLevel;
    }
    
    @Override
    public Biome getBiome(final int x, final int y, final int z) {
        return CraftBiome.minecraftHolderToBukkit(this.getHandle().getNoiseBiome(x >> 2, y >> 2, z >> 2));
    }
    
    @Override
    public Biome getComputedBiome(final int x, final int y, final int z) {
        return CraftBiome.minecraftHolderToBukkit(this.getHandle().getBiome(new BlockPos(x, y, z)));
    }
    
    @Override
    public void setBiome(final int x, final int y, final int z, final Biome biome) {
        Preconditions.checkArgument(biome != Biome.CUSTOM, "Cannot set the biome to %s", biome);
        final Holder<net.minecraft.world.level.biome.Biome> biomeBase = CraftBiome.bukkitToMinecraftHolder(biome);
        this.setBiome(x, y, z, biomeBase);
    }
    
    public abstract void setBiome(final int p0, final int p1, final int p2, final Holder<net.minecraft.world.level.biome.Biome> p3);
    
    @Override
    public BlockState getBlockState(final int x, final int y, final int z) {
        return CraftBlock.at(this.getHandle(), new BlockPos(x, y, z)).getState();
    }
    
    @Override
    public FluidData getFluidData(final int x, final int y, final int z) {
        return PaperFluidData.createData(this.getHandle().getFluidState(new BlockPos(x, y, z)));
    }
    
    @Override
    public BlockData getBlockData(final int x, final int y, final int z) {
        return CraftBlockData.fromData(this.getData(x, y, z));
    }
    
    @Override
    public Material getType(final int x, final int y, final int z) {
        return CraftBlockType.minecraftToBukkit(this.getData(x, y, z).getBlock());
    }
    
    private net.minecraft.world.level.block.state.BlockState getData(final int x, final int y, final int z) {
        return this.getHandle().getBlockState(new BlockPos(x, y, z));
    }
    
    @Override
    public void setBlockData(final int x, final int y, final int z, final BlockData blockData) {
        final WorldGenLevel world = this.getHandle();
        final BlockPos pos = new BlockPos(x, y, z);
        final net.minecraft.world.level.block.state.BlockState old = this.getHandle().getBlockState(pos);
        CraftBlock.setBlockState(world, pos, old, ((CraftBlockData)blockData).getState(), true);
    }
    
    @Override
    public int getHighestBlockYAt(final int x, final int z) {
        return this.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING);
    }
    
    @Override
    public int getHighestBlockYAt(final Location location) {
        return this.getHighestBlockYAt(location.getBlockX(), location.getBlockZ());
    }
    
    @Override
    public int getHighestBlockYAt(final int x, final int z, final HeightMap heightMap) {
        return this.getHandle().getHeight(CraftHeightMap.toNMS(heightMap), x, z);
    }
    
    @Override
    public int getHighestBlockYAt(final Location location, final HeightMap heightMap) {
        return this.getHighestBlockYAt(location.getBlockX(), location.getBlockZ(), heightMap);
    }
    
    @Override
    public boolean generateTree(final Location location, final Random random, final TreeType treeType) {
        final BlockPos pos = CraftLocation.toBlockPosition(location);
        return this.generateTree(this.getHandle(), this.getHandle().getMinecraftWorld().getChunkSource().getGenerator(), pos, new RandomSourceWrapper(random), treeType);
    }
    
    @Override
    public boolean generateTree(final Location location, final Random random, final TreeType treeType, final Consumer<? super BlockState> consumer) {
        return this.generateTree(location, random, treeType, (consumer == null) ? null : (block -> {
            consumer.accept(block);
            return true;
        }));
    }
    
    @Override
    public boolean generateTree(final Location location, final Random random, final TreeType treeType, final Predicate<? super BlockState> predicate) {
        final BlockPos pos = CraftLocation.toBlockPosition(location);
        final BlockStateListPopulator populator = new BlockStateListPopulator(this.getHandle());
        final boolean result = this.generateTree(populator, this.getHandle().getMinecraftWorld().getChunkSource().getGenerator(), pos, new RandomSourceWrapper(random), treeType);
        populator.placeSomeBlocks((predicate == null) ? ($ -> true) : predicate);
        return result;
    }
    
    public boolean generateTree(final WorldGenLevel access, final ChunkGenerator chunkGenerator, final BlockPos pos, final RandomSource random, final TreeType treeType) {
        ResourceKey<ConfiguredFeature<?, ?>> gen = null;
        switch (treeType) {
            case BIG_TREE: {
                gen = TreeFeatures.FANCY_OAK;
                break;
            }
            case BIRCH: {
                gen = TreeFeatures.BIRCH;
                break;
            }
            case REDWOOD: {
                gen = TreeFeatures.SPRUCE;
                break;
            }
            case TALL_REDWOOD: {
                gen = TreeFeatures.PINE;
                break;
            }
            case JUNGLE: {
                gen = TreeFeatures.MEGA_JUNGLE_TREE;
                break;
            }
            case SMALL_JUNGLE: {
                gen = TreeFeatures.JUNGLE_TREE_NO_VINE;
                break;
            }
            case COCOA_TREE: {
                gen = TreeFeatures.JUNGLE_TREE;
                break;
            }
            case JUNGLE_BUSH: {
                gen = TreeFeatures.JUNGLE_BUSH;
                break;
            }
            case RED_MUSHROOM: {
                gen = TreeFeatures.HUGE_RED_MUSHROOM;
                break;
            }
            case BROWN_MUSHROOM: {
                gen = TreeFeatures.HUGE_BROWN_MUSHROOM;
                break;
            }
            case SWAMP: {
                gen = TreeFeatures.SWAMP_OAK;
                break;
            }
            case ACACIA: {
                gen = TreeFeatures.ACACIA;
                break;
            }
            case DARK_OAK: {
                gen = TreeFeatures.DARK_OAK;
                break;
            }
            case MEGA_REDWOOD: {
                gen = TreeFeatures.MEGA_SPRUCE;
                break;
            }
            case MEGA_PINE: {
                gen = TreeFeatures.MEGA_PINE;
                break;
            }
            case TALL_BIRCH: {
                gen = TreeFeatures.SUPER_BIRCH_BEES_0002;
                break;
            }
            case CHORUS_PLANT: {
                ChorusFlowerBlock.generatePlant(access, pos, random, 8);
                return true;
            }
            case CRIMSON_FUNGUS: {
                gen = (this.isNormalWorld() ? TreeFeatures.CRIMSON_FUNGUS_PLANTED : TreeFeatures.CRIMSON_FUNGUS);
                break;
            }
            case WARPED_FUNGUS: {
                gen = (this.isNormalWorld() ? TreeFeatures.WARPED_FUNGUS_PLANTED : TreeFeatures.WARPED_FUNGUS);
                break;
            }
            case AZALEA: {
                gen = TreeFeatures.AZALEA_TREE;
                break;
            }
            case MANGROVE: {
                gen = TreeFeatures.MANGROVE;
                break;
            }
            case TALL_MANGROVE: {
                gen = TreeFeatures.TALL_MANGROVE;
                break;
            }
            case CHERRY: {
                gen = TreeFeatures.CHERRY;
                break;
            }
            case PALE_OAK: {
                gen = TreeFeatures.PALE_OAK;
                break;
            }
            case PALE_OAK_CREAKING: {
                gen = TreeFeatures.PALE_OAK_CREAKING;
                break;
            }
            default: {
                gen = TreeFeatures.OAK;
                break;
            }
        }
        final Holder<ConfiguredFeature<?, ?>> holder = access.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.CONFIGURED_FEATURE).get(gen).orElse(null);
        return holder != null && holder.value().place(access, chunkGenerator, random, pos);
    }
    
    @Override
    public Entity spawnEntity(final Location loc, final EntityType type, final boolean randomizeData) {
        return this.spawn(loc, type.getEntityClass(), null, CreatureSpawnEvent.SpawnReason.CUSTOM, randomizeData);
    }
    
    @Override
    public List<Entity> getEntities() {
        final List<Entity> list = new ArrayList<Entity>();
        this.getNMSEntities().forEach(entity -> {
            final Entity bukkitEntity = entity.getBukkitEntity();
            if (bukkitEntity != null && (!this.isNormalWorld() || bukkitEntity.isValid())) {
                list.add(bukkitEntity);
            }
            return;
        });
        return list;
    }
    
    @Override
    public List<LivingEntity> getLivingEntities() {
        final List<LivingEntity> list = new ArrayList<LivingEntity>();
        this.getNMSEntities().forEach(entity -> {
            final Entity bukkitEntity = entity.getBukkitEntity();
            if (bukkitEntity instanceof LivingEntity && (!this.isNormalWorld() || bukkitEntity.isValid())) {
                list.add(bukkitEntity);
            }
            return;
        });
        return list;
    }
    
    @Override
    public <T extends Entity> Collection<T> getEntitiesByClass(final Class<T> clazz) {
        final Collection<T> list = new ArrayList<T>();
        this.getNMSEntities().forEach(entity -> {
            final Entity bukkitEntity = entity.getBukkitEntity();
            if (bukkitEntity == null) {
                return;
            }
            else {
                final Class<?> bukkitClass = bukkitEntity.getClass();
                if (clazz.isAssignableFrom(bukkitClass) && (!this.isNormalWorld() || bukkitEntity.isValid())) {
                    list.add(bukkitEntity);
                }
                return;
            }
        });
        return list;
    }
    
    @Override
    public Collection<Entity> getEntitiesByClasses(final Class<?>... classes) {
        final Collection<Entity> list = new ArrayList<Entity>();
        this.getNMSEntities().forEach(entity -> {
            final Entity bukkitEntity = entity.getBukkitEntity();
            if (bukkitEntity == null) {
                return;
            }
            else {
                final Class<?> bukkitClass = bukkitEntity.getClass();
                final int length = classes.length;
                int i = 0;
                while (i < length) {
                    final Class<?> clazz = classes[i];
                    if (clazz.isAssignableFrom(bukkitClass)) {
                        if (!this.isNormalWorld() || bukkitEntity.isValid()) {
                            list.add(bukkitEntity);
                            break;
                        }
                        else {
                            break;
                        }
                    }
                    else {
                        ++i;
                    }
                }
                return;
            }
        });
        return list;
    }
    
    public abstract Iterable<net.minecraft.world.entity.Entity> getNMSEntities();
    
    @Override
    public <T extends Entity> T createEntity(final Location location, final Class<T> clazz) throws IllegalArgumentException {
        final net.minecraft.world.entity.Entity entity = this.createEntity(location, clazz, true);
        if (!this.isNormalWorld()) {
            entity.generation = true;
        }
        return (T)entity.getBukkitEntity();
    }
    
    @Override
    public <T extends Entity> T spawn(final Location location, final Class<T> clazz, final Consumer<? super T> function) throws IllegalArgumentException {
        return this.spawn(location, clazz, function, CreatureSpawnEvent.SpawnReason.CUSTOM);
    }
    
    @Override
    public <T extends Entity> T spawn(final Location location, final Class<T> clazz, final boolean randomizeData, final Consumer<? super T> function) throws IllegalArgumentException {
        return this.spawn(location, clazz, function, CreatureSpawnEvent.SpawnReason.CUSTOM, randomizeData);
    }
    
    @Override
    public <T extends Entity> T spawn(final Location location, final Class<T> clazz, final Consumer<? super T> function, final CreatureSpawnEvent.SpawnReason reason) throws IllegalArgumentException {
        return this.spawn(location, clazz, function, reason, true);
    }
    
    public <T extends Entity> T spawn(final Location location, final Class<T> clazz, final Consumer<? super T> function, final CreatureSpawnEvent.SpawnReason reason, final boolean randomizeData) throws IllegalArgumentException {
        final net.minecraft.world.entity.Entity entity = this.createEntity(location, clazz, randomizeData);
        return this.addEntity(entity, reason, function, randomizeData);
    }
    
    @Override
    public <T extends Entity> T addEntity(final T entity) {
        Preconditions.checkArgument(!entity.isInWorld(), (Object)"Entity has already been added to a world");
        final net.minecraft.world.entity.Entity nmsEntity = ((CraftEntity)entity).getHandle();
        if (nmsEntity.level() != this.getHandle().getLevel()) {
            throw new IllegalArgumentException(String.valueOf(entity) + " wasn't created with this world, you must create the entity with the world you want to add it to.");
        }
        this.addEntityWithPassengers(nmsEntity, CreatureSpawnEvent.SpawnReason.CUSTOM);
        return (T)nmsEntity.getBukkitEntity();
    }
    
    public <T extends Entity> T addEntity(final net.minecraft.world.entity.Entity entity, final CreatureSpawnEvent.SpawnReason reason) throws IllegalArgumentException {
        return this.addEntity(entity, reason, (Consumer<? super T>)null, true);
    }
    
    public <T extends Entity> T addEntity(final net.minecraft.world.entity.Entity entity, final CreatureSpawnEvent.SpawnReason reason, final Consumer<? super T> function, final boolean randomizeData) throws IllegalArgumentException {
        Preconditions.checkArgument(entity != null, (Object)"Cannot spawn null entity");
        if (randomizeData && entity instanceof Mob) {
            ((Mob)entity).finalizeSpawn(this.getHandle(), this.getHandle().getCurrentDifficultyAt(entity.blockPosition()), EntitySpawnReason.COMMAND, null);
        }
        if (!this.isNormalWorld()) {
            entity.generation = true;
        }
        if (function != null) {
            function.accept((Object)entity.getBukkitEntity());
        }
        this.addEntityToWorld(entity, reason);
        return (T)entity.getBukkitEntity();
    }
    
    public abstract void addEntityToWorld(final net.minecraft.world.entity.Entity p0, final CreatureSpawnEvent.SpawnReason p1);
    
    public abstract void addEntityWithPassengers(final net.minecraft.world.entity.Entity p0, final CreatureSpawnEvent.SpawnReason p1);
    
    public net.minecraft.world.entity.Entity createEntity(final Location location, Class<? extends Entity> clazz, final boolean randomizeData) throws IllegalArgumentException {
        Preconditions.checkArgument(location != null, (Object)"Location cannot be null");
        Preconditions.checkArgument(clazz != null, (Object)"Entity class cannot be null");
        Consumer<net.minecraft.world.entity.Entity> runOld = other -> {};
        if (clazz == AbstractArrow.class) {
            clazz = Arrow.class;
        }
        else if (clazz == AbstractHorse.class) {
            clazz = Horse.class;
        }
        else if (clazz == AbstractCow.class) {
            clazz = Cow.class;
        }
        else if (clazz == Fireball.class) {
            clazz = LargeFireball.class;
        }
        else if (clazz == ThrownPotion.class) {
            clazz = SplashPotion.class;
        }
        else if (clazz == Minecart.class) {
            clazz = RideableMinecart.class;
        }
        else if (clazz == SizedFireball.class) {
            clazz = LargeFireball.class;
        }
        else if (clazz == TippedArrow.class) {
            clazz = Arrow.class;
            runOld = (other -> ((Arrow)other.getBukkitEntity()).setBasePotionType(PotionType.WATER));
        }
        final CraftEntityTypes.EntityTypeData<?, ?> entityTypeData = CraftEntityTypes.getEntityTypeData((Class<?>)clazz);
        if (entityTypeData == null || entityTypeData.spawnFunction() == null) {
            if (CraftEntity.class.isAssignableFrom(clazz)) {
                throw new IllegalArgumentException(String.format("Cannot spawn an entity from its CraftBukkit implementation class '%s' use the Bukkit class instead. You can get the Bukkit representation via Entity#getType()#getEntityClass()", clazz.getName()));
            }
            throw new IllegalArgumentException("Cannot spawn an entity for " + clazz.getName());
        }
        else {
            if (!this.isEnabled(entityTypeData.entityType())) {
                throw new IllegalArgumentException("Cannot spawn an entity for " + clazz.getName() + " because it is not an enabled feature");
            }
            final net.minecraft.world.entity.Entity entity = (net.minecraft.world.entity.Entity)entityTypeData.spawnFunction().apply(new CraftEntityTypes.SpawnData(this.getHandle(), location, randomizeData, this.isNormalWorld()));
            if (entity != null) {
                runOld.accept(entity);
                return entity;
            }
            throw new IllegalArgumentException("Cannot spawn an entity for " + clazz.getName());
        }
    }
    
    @Override
    public MoonPhase getMoonPhase() {
        return MoonPhase.getPhase(this.getHandle().getLevel().getDayTime() / 24000L);
    }
    
    @Override
    public NamespacedKey getKey() {
        return CraftNamespacedKey.fromMinecraft(this.getHandle().getLevel().dimension().identifier());
    }
    
    @Override
    public boolean lineOfSightExists(final Location from, final Location to) {
        Preconditions.checkArgument(from != null, (Object)"from parameter in lineOfSightExists cannot be null");
        Preconditions.checkArgument(to != null, (Object)"to parameter in lineOfSightExists cannot be null");
        if (from.getWorld() != to.getWorld()) {
            return false;
        }
        final Vec3 start = new Vec3(from.getX(), from.getY(), from.getZ());
        final Vec3 end = new Vec3(to.getX(), to.getY(), to.getZ());
        return end.distanceToSqr(start) <= Mth.square(128.0) && this.getHandle().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }
    
    @Override
    public boolean hasCollisionsIn(@NotNull final BoundingBox boundingBox) {
        final AABB aabb = new AABB(boundingBox.getMinX(), boundingBox.getMinY(), boundingBox.getMinZ(), boundingBox.getMaxX(), boundingBox.getMaxY(), boundingBox.getMaxZ());
        return !this.getHandle().noCollision(aabb);
    }
    
    @Override
    public Set<FeatureFlag> getFeatureFlags() {
        return PaperFeatureFlagProviderImpl.fromNms(this.getHandle().enabledFeatures());
    }
}
