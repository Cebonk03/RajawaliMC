// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import com.mojang.logging.LogUtils;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityProcessor;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Optional;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EquipmentTable;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Mob;
import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.entity.EntityTypeTest;
import com.destroystokyo.paper.event.entity.PreSpawnerSpawnEvent;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.Difficulty;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.random.WeightedList;
import org.slf4j.Logger;

public abstract class BaseSpawner
{
    private static final Logger LOGGER;
    public static final String SPAWN_DATA_TAG = "SpawnData";
    private static final int EVENT_SPAWN = 1;
    private static final int DEFAULT_SPAWN_DELAY = 20;
    private static final int DEFAULT_MIN_SPAWN_DELAY = 200;
    private static final int DEFAULT_MAX_SPAWN_DELAY = 800;
    private static final int DEFAULT_SPAWN_COUNT = 4;
    private static final int DEFAULT_MAX_NEARBY_ENTITIES = 6;
    private static final int DEFAULT_REQUIRED_PLAYER_RANGE = 16;
    private static final int DEFAULT_SPAWN_RANGE = 4;
    public int spawnDelay;
    public WeightedList<SpawnData> spawnPotentials;
    public SpawnData nextSpawnData;
    private double spin;
    private double oSpin;
    public int minSpawnDelay;
    public int maxSpawnDelay;
    public int spawnCount;
    private Entity displayEntity;
    public int maxNearbyEntities;
    public int requiredPlayerRange;
    public int spawnRange;
    private int tickDelay;
    
    public BaseSpawner() {
        this.spawnDelay = 20;
        this.spawnPotentials = WeightedList.of();
        this.minSpawnDelay = UniverseConfig.spawnerMinSpawnDelay;
        this.maxSpawnDelay = UniverseConfig.spawnerMaxSpawnDelay;
        this.spawnCount = UniverseConfig.spawnerSpawnCount;
        this.maxNearbyEntities = UniverseConfig.spawnerMaxNearbyEntities;
        this.requiredPlayerRange = UniverseConfig.spawnerRequiredPlayerRange;
        this.spawnRange = UniverseConfig.spawnerSpawnRange;
        this.tickDelay = 0;
    }
    
    public void setEntityId(final EntityType<?> type, final Level level, final RandomSource random, final BlockPos pos) {
        this.getOrCreateNextSpawnData(level, random, pos).getEntityToSpawn().putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        this.spawnPotentials = WeightedList.of();
    }
    
    public boolean isNearPlayer(final Level level, final BlockPos pos) {
        return level.hasNearbyAlivePlayerThatAffectsSpawningForSpawner(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.requiredPlayerRange);
    }
    
    public void clientTick(final Level level, final BlockPos pos) {
        if (!this.isNearPlayer(level, pos)) {
            this.oSpin = this.spin;
        }
        else if (this.displayEntity != null) {
            final RandomSource random = level.getRandom();
            final double d = pos.getX() + random.nextDouble();
            final double d2 = pos.getY() + random.nextDouble();
            final double d3 = pos.getZ() + random.nextDouble();
            level.addParticle(ParticleTypes.SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, d, d2, d3, 0.0, 0.0, 0.0);
            if (this.spawnDelay > 0) {
                --this.spawnDelay;
            }
            this.oSpin = this.spin;
            this.spin = (this.spin + 1000.0f / (this.spawnDelay + 200.0f)) % 360.0;
        }
    }
    
    public void serverTick(final ServerLevel level, final BlockPos pos) {
        if (this.spawnCount <= 0 || this.maxNearbyEntities <= 0) {
            return;
        }
        if (this.spawnDelay > 0 && --this.tickDelay > 0) {
            return;
        }
        this.tickDelay = level.paperConfig().tickRates.mobSpawner;
        if (this.tickDelay == -1) {
            return;
        }
        if (level.isSpawnerBlockEnabled() && (UniverseConfig.disableSpawnerCheckForNearbyPlayers || this.isNearPlayer(level, pos))) {
            if (this.spawnDelay < -this.tickDelay) {
                this.delay(level, pos);
            }
            if (this.spawnDelay <= 0) {
                boolean flag = false;
                final RandomSource random = level.getRandom();
                final SpawnData nextSpawnData = this.getOrCreateNextSpawnData(level, random, pos);
                for (int i = 0; i < this.spawnCount; ++i) {
                    try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(this::toString, BaseSpawner.LOGGER)) {
                        final ValueInput valueInput = TagValueInput.create(scopedCollector, level.registryAccess(), nextSpawnData.getEntityToSpawn());
                        final Optional<EntityType<?>> optional = EntityType.by(valueInput);
                        if (optional.isEmpty()) {
                            this.delay(level, pos);
                            scopedCollector.close();
                            return;
                        }
                        final Vec3 vec3 = valueInput.read("Pos", Vec3.CODEC).orElseGet(() -> new Vec3(pos.getX() + (random.nextDouble() - random.nextDouble()) * this.spawnRange + 0.5, pos.getY() + random.nextInt(3) - 1, pos.getZ() + (random.nextDouble() - random.nextDouble()) * this.spawnRange + 0.5));
                        if (UniverseConfig.disableSpawnerCollisionCheck || level.noCollision(optional.get().getSpawnAABB(vec3.x, vec3.y, vec3.z))) {
                            final BlockPos blockPos = BlockPos.containing(vec3);
                            if (nextSpawnData.getCustomSpawnRules().isPresent()) {
                                if (!optional.get().getCategory().isFriendly() && level.getDifficulty() == Difficulty.PEACEFUL) {
                                    scopedCollector.close();
                                    continue;
                                }
                                final SpawnData.CustomSpawnRules customSpawnRules = nextSpawnData.getCustomSpawnRules().get();
                                if (!UniverseConfig.disableSpawnerCollisionCheck && !customSpawnRules.isValidPosition(blockPos, level)) {
                                    scopedCollector.close();
                                    continue;
                                }
                            }
                            else if (!UniverseConfig.disableSpawnerRulesCheck && !SpawnPlacements.checkSpawnRules(optional.get(), level, EntitySpawnReason.SPAWNER, blockPos, level.getRandom())) {
                                scopedCollector.close();
                                continue;
                            }
                            final PreSpawnerSpawnEvent event = new PreSpawnerSpawnEvent(CraftLocation.toBukkit(vec3, level), CraftEntityType.minecraftToBukkit(optional.get()), CraftLocation.toBukkit(pos, level));
                            if (!event.callEvent()) {
                                flag = true;
                                if (event.shouldAbortSpawn()) {
                                    scopedCollector.close();
                                    break;
                                }
                                scopedCollector.close();
                                continue;
                            }
                            else {
                                final Entity entity = EntityType.loadEntityRecursive(valueInput, level, EntitySpawnReason.SPAWNER, entity1 -> {
                                    entity1.snapTo(vec3.x, vec3.y, vec3.z, entity1.getYRot(), entity1.getXRot());
                                    return entity1;
                                });
                                if (entity == null) {
                                    this.delay(level, pos);
                                    scopedCollector.close();
                                    return;
                                }
                                if (!UniverseConfig.disableSpawnerMaxNearbyCheck) {
                                    final int size = level.getEntities(EntityTypeTest.forExactClass(entity.getClass()), new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).inflate(this.spawnRange), EntitySelector.NO_SPECTATORS).size();
                                    if (size >= this.maxNearbyEntities) {
                                        this.delay(level, pos);
                                        scopedCollector.close();
                                        return;
                                    }
                                }
                                entity.snapTo(entity.getX(), entity.getY(), entity.getZ(), random.nextFloat() * 360.0f, 0.0f);
                                if (entity instanceof final Mob mob) {
                                    if ((nextSpawnData.getCustomSpawnRules().isEmpty() && !UniverseConfig.disableSpawnerRulesCheck && !mob.checkSpawnRules(level, EntitySpawnReason.SPAWNER)) || (!UniverseConfig.disableSpawnerCollisionCheck && !mob.checkSpawnObstruction(level))) {
                                        scopedCollector.close();
                                        continue;
                                    }
                                    final boolean flag2 = nextSpawnData.getEntityToSpawn().size() == 1 && nextSpawnData.getEntityToSpawn().getString("id").isPresent();
                                    if (flag2) {
                                        ((Mob)entity).finalizeSpawn(level, level.getCurrentDifficultyAt(entity.blockPosition()), EntitySpawnReason.SPAWNER, null);
                                    }
                                    final Optional<EquipmentTable> equipment = nextSpawnData.getEquipment();
                                    final Mob obj = mob;
                                    Objects.requireNonNull(obj);
                                    equipment.ifPresent(obj::equip);
                                    if (mob.level().spigotConfig.nerfSpawnerMobs) {
                                        mob.aware = false;
                                    }
                                }
                                entity.spawnedViaMobSpawner = true;
                                entity.spawnReason = CreatureSpawnEvent.SpawnReason.SPAWNER;
                                flag = true;
                                if (CraftEventFactory.callSpawnerSpawnEvent(entity, pos).isCancelled()) {
                                    scopedCollector.close();
                                    continue;
                                }
                                if (!level.tryAddFreshEntityWithPassengers(entity, CreatureSpawnEvent.SpawnReason.SPAWNER)) {
                                    this.delay(level, pos);
                                    scopedCollector.close();
                                    return;
                                }
                                if (!UniverseConfig.disableSpawnerParticles) {
                                    level.levelEvent(2004, pos, 0);
                                    level.gameEvent(entity, GameEvent.ENTITY_PLACE, blockPos);
                                    if (entity instanceof final Mob mob2) {
                                        mob2.spawnAnim();
                                    }
                                }
                            }
                        }
                    }
                }
                if (flag) {
                    this.delay(level, pos);
                }
                return;
            }
            this.spawnDelay -= this.tickDelay;
        }
    }
    
    public void delay(final Level level, final BlockPos pos) {
        final RandomSource randomSource = level.random;
        if (this.maxSpawnDelay <= this.minSpawnDelay) {
            this.spawnDelay = this.minSpawnDelay;
        }
        else {
            this.spawnDelay = this.minSpawnDelay + randomSource.nextInt(this.maxSpawnDelay - this.minSpawnDelay);
        }
        this.spawnPotentials.getRandom(randomSource).ifPresent(spawnData -> this.setNextSpawnData(level, pos, spawnData));
        if (!UniverseConfig.disableSpawnerParticles) {
            this.broadcastEvent(level, pos, 1);
        }
    }
    
    public void load(final Level level, final BlockPos pos, final ValueInput input) {
        this.spawnDelay = input.getIntOr("Paper.Delay", input.getShortOr("Delay", (short)20));
        input.read("SpawnData", SpawnData.CODEC).ifPresent(spawnData -> this.setNextSpawnData(level, pos, spawnData));
        this.spawnPotentials = input.read("SpawnPotentials", SpawnData.LIST_CODEC).orElseGet(() -> {
            SpawnData nextSpawnData = null;
            if (this.nextSpawnData != null) {
                nextSpawnData = this.nextSpawnData;
            }
            else {
                new(net.minecraft.world.level.SpawnData.class)();
                new SpawnData();
            }
            return WeightedList.of(nextSpawnData);
        });
        this.minSpawnDelay = input.getIntOr("Paper.MinSpawnDelay", input.getIntOr("MinSpawnDelay", 200));
        this.maxSpawnDelay = input.getIntOr("Paper.MaxSpawnDelay", input.getIntOr("MaxSpawnDelay", 800));
        this.spawnCount = input.getIntOr("SpawnCount", 4);
        this.maxNearbyEntities = input.getIntOr("MaxNearbyEntities", 6);
        this.requiredPlayerRange = input.getIntOr("RequiredPlayerRange", 16);
        this.spawnRange = input.getIntOr("SpawnRange", 4);
        this.displayEntity = null;
    }
    
    public void save(final ValueOutput output) {
        if (this.spawnDelay > 32767) {
            output.putInt("Paper.Delay", this.spawnDelay);
        }
        output.putShort("Delay", (short)Math.min(32767, this.spawnDelay));
        if (this.minSpawnDelay > 32767 || this.maxSpawnDelay > 32767) {
            output.putInt("Paper.MinSpawnDelay", this.minSpawnDelay);
            output.putInt("Paper.MaxSpawnDelay", this.maxSpawnDelay);
        }
        output.putShort("MinSpawnDelay", (short)Math.min(32767, this.minSpawnDelay));
        output.putShort("MaxSpawnDelay", (short)Math.min(32767, this.maxSpawnDelay));
        output.putShort("SpawnCount", (short)this.spawnCount);
        output.putShort("MaxNearbyEntities", (short)this.maxNearbyEntities);
        output.putShort("RequiredPlayerRange", (short)this.requiredPlayerRange);
        output.putShort("SpawnRange", (short)this.spawnRange);
        output.storeNullable("SpawnData", SpawnData.CODEC, this.nextSpawnData);
        output.store("SpawnPotentials", SpawnData.LIST_CODEC, this.spawnPotentials);
    }
    
    public Entity getOrCreateDisplayEntity(final Level level, final BlockPos pos) {
        if (this.displayEntity == null) {
            final CompoundTag entityToSpawn = this.getOrCreateNextSpawnData(level, level.getRandom(), pos).getEntityToSpawn();
            if (entityToSpawn.getString("id").isEmpty()) {
                return null;
            }
            this.displayEntity = EntityType.loadEntityRecursive(entityToSpawn, level, EntitySpawnReason.SPAWNER, EntityProcessor.NOP);
            if (entityToSpawn.size() != 1 || this.displayEntity instanceof Mob) {}
        }
        return this.displayEntity;
    }
    
    public boolean onEventTriggered(final Level level, final int id) {
        if (id == 1) {
            if (level.isClientSide()) {
                this.spawnDelay = this.minSpawnDelay;
            }
            return true;
        }
        return false;
    }
    
    public void setNextSpawnData(final Level level, final BlockPos pos, final SpawnData nextSpawnData) {
        this.nextSpawnData = nextSpawnData;
    }
    
    private SpawnData getOrCreateNextSpawnData(final Level level, final RandomSource random, final BlockPos pos) {
        if (this.nextSpawnData != null) {
            return this.nextSpawnData;
        }
        this.setNextSpawnData(level, pos, this.spawnPotentials.getRandom(random).orElseGet(SpawnData::new));
        return this.nextSpawnData;
    }
    
    public abstract void broadcastEvent(final Level p0, final BlockPos p1, final int p2);
    
    public double getSpin() {
        return this.spin;
    }
    
    public double getOSpin() {
        return this.oSpin;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
