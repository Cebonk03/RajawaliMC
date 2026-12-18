// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.trialspawner;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.SpawnData;
import java.util.stream.Stream;
import net.minecraft.util.Util;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.Objects;
import java.util.Set;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.core.Direction;
import java.util.Iterator;
import java.util.List;
import net.minecraft.util.Mth;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import java.util.ArrayList;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Position;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import java.util.Optional;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;

public enum TrialSpawnerState implements StringRepresentable
{
    INACTIVE("inactive", 0, ParticleEmission.NONE, -1.0, false), 
    WAITING_FOR_PLAYERS("waiting_for_players", 4, ParticleEmission.SMALL_FLAMES, 200.0, true), 
    ACTIVE("active", 8, ParticleEmission.FLAMES_AND_SMOKE, 1000.0, true), 
    WAITING_FOR_REWARD_EJECTION("waiting_for_reward_ejection", 8, ParticleEmission.SMALL_FLAMES, -1.0, false), 
    EJECTING_REWARD("ejecting_reward", 8, ParticleEmission.SMALL_FLAMES, -1.0, false), 
    COOLDOWN("cooldown", 0, ParticleEmission.SMOKE_INSIDE_AND_TOP_FACE, -1.0, false);
    
    private static final float DELAY_BEFORE_EJECT_AFTER_KILLING_LAST_MOB = 40.0f;
    private static final int TIME_BETWEEN_EACH_EJECTION;
    private final String name;
    private final int lightLevel;
    private final double spinningMobSpeed;
    private final ParticleEmission particleEmission;
    private final boolean isCapableOfSpawning;
    
    private TrialSpawnerState(final String name, final int lightLevel, final ParticleEmission particleEmission, final double spinningMobSpeed, final boolean isCapableOfSpawning) {
        this.name = name;
        this.lightLevel = lightLevel;
        this.particleEmission = particleEmission;
        this.spinningMobSpeed = spinningMobSpeed;
        this.isCapableOfSpawning = isCapableOfSpawning;
    }
    
    TrialSpawnerState tickAndGetNext(final BlockPos pos, final TrialSpawner spawner, final ServerLevel level) {
        final TrialSpawnerStateData stateData = spawner.getStateData();
        final TrialSpawnerConfig trialSpawnerConfig = spawner.activeConfig();
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> (stateData.getOrCreateDisplayEntity(spawner, level, TrialSpawnerState.WAITING_FOR_PLAYERS) == null) ? this : TrialSpawnerState.WAITING_FOR_PLAYERS;
            case 1 -> {
                if (!spawner.canSpawnInLevel(level)) {
                    stateData.resetStatistics();
                    yield this;
                }
                if (!stateData.hasMobToSpawn(spawner, level.random)) {
                    yield TrialSpawnerState.INACTIVE;
                }
                stateData.tryDetectPlayers(level, pos, spawner);
                yield stateData.detectedPlayers.isEmpty() ? this : TrialSpawnerState.ACTIVE;
            }
            case 2 -> {
                if (!spawner.canSpawnInLevel(level)) {
                    stateData.resetStatistics();
                    yield TrialSpawnerState.WAITING_FOR_PLAYERS;
                }
                if (!stateData.hasMobToSpawn(spawner, level.random)) {
                    yield TrialSpawnerState.INACTIVE;
                }
                final int i = stateData.countAdditionalPlayers(pos);
                stateData.tryDetectPlayers(level, pos, spawner);
                if (spawner.isOminous()) {
                    this.spawnOminousOminousItemSpawner(level, pos, spawner);
                }
                if (stateData.hasFinishedSpawningAllMobs(trialSpawnerConfig, i)) {
                    if (stateData.haveAllCurrentMobsDied()) {
                        stateData.cooldownEndsAt = level.getGameTime() + spawner.getTargetCooldownLength();
                        stateData.totalMobsSpawned = 0;
                        stateData.nextMobSpawnsAt = 0L;
                        yield TrialSpawnerState.WAITING_FOR_REWARD_EJECTION;
                    }
                }
                else if (stateData.isReadyToSpawnNextMob(level, trialSpawnerConfig, i)) {
                    spawner.spawnMob(level, pos).ifPresent(uuid -> {
                        stateData.currentMobs.add(uuid);
                        ++stateData.totalMobsSpawned;
                        stateData.nextMobSpawnsAt = level.getGameTime() + trialSpawnerConfig.ticksBetweenSpawn();
                        trialSpawnerConfig.spawnPotentialsDefinition().getRandom(level.getRandom()).ifPresent(spawnData -> {
                            stateData.nextSpawnData = Optional.of(spawnData);
                            spawner.markUpdated();
                        });
                        return;
                    });
                }
                yield this;
            }
            case 3 -> {
                if (stateData.isReadyToOpenShutter(level, 40.0f, spawner.getTargetCooldownLength())) {
                    level.playSound(null, pos, SoundEvents.TRIAL_SPAWNER_OPEN_SHUTTER, SoundSource.BLOCKS);
                    yield TrialSpawnerState.EJECTING_REWARD;
                }
                yield this;
            }
            case 4 -> {
                if (!stateData.isReadyToEjectItems(level, (float)TrialSpawnerState.TIME_BETWEEN_EACH_EJECTION, spawner.getTargetCooldownLength())) {
                    yield this;
                }
                if (stateData.detectedPlayers.isEmpty()) {
                    level.playSound(null, pos, SoundEvents.TRIAL_SPAWNER_CLOSE_SHUTTER, SoundSource.BLOCKS);
                    stateData.ejectingLootTable = Optional.empty();
                    yield TrialSpawnerState.COOLDOWN;
                }
                if (stateData.ejectingLootTable.isEmpty()) {
                    stateData.ejectingLootTable = trialSpawnerConfig.lootTablesToEject().getRandom(level.getRandom());
                }
                stateData.ejectingLootTable.ifPresent(resourceKey -> spawner.ejectReward(level, pos, resourceKey));
                stateData.detectedPlayers.remove(stateData.detectedPlayers.iterator().next());
                yield this;
            }
            case 5 -> {
                stateData.tryDetectPlayers(level, pos, spawner);
                if (!stateData.detectedPlayers.isEmpty()) {
                    stateData.totalMobsSpawned = 0;
                    stateData.nextMobSpawnsAt = 0L;
                    yield TrialSpawnerState.ACTIVE;
                }
                if (stateData.isCooldownFinished(level)) {
                    spawner.removeOminous(level, pos);
                    stateData.reset();
                    yield TrialSpawnerState.WAITING_FOR_PLAYERS;
                }
                yield this;
            }
        };
    }
    
    private void spawnOminousOminousItemSpawner(final ServerLevel level, final BlockPos pos, final TrialSpawner spawner) {
        final TrialSpawnerStateData stateData = spawner.getStateData();
        final TrialSpawnerConfig trialSpawnerConfig = spawner.activeConfig();
        final ItemStack itemStack = stateData.getDispensingItems(level, trialSpawnerConfig, pos).getRandom(level.random).orElse(ItemStack.EMPTY);
        if (!itemStack.isEmpty() && this.timeToSpawnItemSpawner(level, stateData)) {
            calculatePositionToSpawnSpawner(level, pos, spawner, stateData).ifPresent(vec3 -> {
                final OminousItemSpawner ominousItemSpawner = OminousItemSpawner.create(level, itemStack);
                ominousItemSpawner.snapTo(vec3);
                level.addFreshEntity(ominousItemSpawner);
                final float f = (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2f + 1.0f;
                level.playSound(null, BlockPos.containing(vec3), SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM_BEGIN, SoundSource.BLOCKS, 1.0f, f);
                stateData.cooldownEndsAt = level.getGameTime() + spawner.ominousConfig().ticksBetweenItemSpawners();
            });
        }
    }
    
    private static Optional<Vec3> calculatePositionToSpawnSpawner(final ServerLevel level, final BlockPos pos, final TrialSpawner spawner, final TrialSpawnerStateData data) {
        final List<Player> list = new ArrayList<Player>();
        for (final UUID uuid : data.detectedPlayers) {
            final Player player = level.getPlayerByUUID(uuid);
            if (player != null && !player.isCreative() && !player.isSpectator() && player.isAlive() && player.distanceToSqr(pos.getCenter()) <= Mth.square(spawner.getRequiredPlayerRange())) {
                list.add(player);
            }
        }
        if (list.isEmpty()) {
            return Optional.empty();
        }
        final Entity entity = selectEntityToSpawnItemAbove(list, data.currentMobs, spawner, pos, level);
        return (entity == null) ? Optional.empty() : calculatePositionAbove(entity, level);
    }
    
    private static Optional<Vec3> calculatePositionAbove(final Entity entity, final ServerLevel level) {
        final Vec3 vec3 = entity.position();
        final Vec3 vec4 = vec3.relative(Direction.UP, entity.getBbHeight() + 2.0f + level.random.nextInt(4));
        final BlockHitResult blockHitResult = level.clip(new ClipContext(vec3, vec4, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        final Vec3 vec5 = blockHitResult.getBlockPos().getCenter().relative(Direction.DOWN, 1.0);
        final BlockPos blockPos = BlockPos.containing(vec5);
        return level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty() ? Optional.of(vec5) : Optional.empty();
    }
    
    private static Entity selectEntityToSpawnItemAbove(final List<Player> player, final Set<UUID> currentMobs, final TrialSpawner spawner, final BlockPos pos, final ServerLevel level) {
        final Stream<Object> stream2 = currentMobs.stream();
        Objects.requireNonNull(level);
        final Stream<Entity> stream = stream2.map((Function<? super Object, ?>)level::getEntity).filter((Predicate<? super Entity>)Objects::nonNull).filter(entity -> entity.isAlive() && entity.distanceToSqr(pos.getCenter()) <= Mth.square(spawner.getRequiredPlayerRange()));
        final List<? extends Entity> list = level.random.nextBoolean() ? stream.toList() : player;
        if (list.isEmpty()) {
            return null;
        }
        return (list.size() == 1) ? list.getFirst() : ((Entity)Util.getRandom(list, level.random));
    }
    
    private boolean timeToSpawnItemSpawner(final ServerLevel level, final TrialSpawnerStateData data) {
        return level.getGameTime() >= data.cooldownEndsAt;
    }
    
    public int lightLevel() {
        return this.lightLevel;
    }
    
    public double spinningMobSpeed() {
        return this.spinningMobSpeed;
    }
    
    public boolean hasSpinningMob() {
        return this.spinningMobSpeed >= 0.0;
    }
    
    public boolean isCapableOfSpawning() {
        return this.isCapableOfSpawning;
    }
    
    public void emitParticles(final Level level, final BlockPos pos, final boolean isOminous) {
        this.particleEmission.emit(level, level.getRandom(), pos, isOminous);
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    static {
        TIME_BETWEEN_EACH_EJECTION = Mth.floor(30.0f);
    }
    
    static class LightLevel
    {
        private static final int UNLIT = 0;
        private static final int HALF_LIT = 4;
        private static final int LIT = 8;
        
        private LightLevel() {
        }
    }
    
    interface ParticleEmission
    {
        public static final ParticleEmission NONE = (level, random, pos, isOminous) -> {};
        public static final ParticleEmission SMALL_FLAMES = (level, random, pos, isOminous) -> {
            if (random.nextInt(2) == 0) {
                final Vec3 vec3 = pos.getCenter().offsetRandom(random, 0.9f);
                addParticle(isOminous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME, vec3, level);
            }
            return;
        };
        public static final ParticleEmission FLAMES_AND_SMOKE = (level, random, pos, isOminous) -> {
            final Vec3 vec4 = pos.getCenter().offsetRandom(random, 1.0f);
            addParticle(ParticleTypes.SMOKE, vec4, level);
            addParticle(isOminous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, vec4, level);
            return;
        };
        public static final ParticleEmission SMOKE_INSIDE_AND_TOP_FACE = (level, random, pos, isOminous) -> {
            final Vec3 vec5 = pos.getCenter().offsetRandom(random, 0.9f);
            if (random.nextInt(3) == 0) {
                addParticle(ParticleTypes.SMOKE, vec5, level);
            }
            if (level.getGameTime() % 20L == 0L) {
                final Vec3 vec6 = pos.getCenter().add(0.0, 0.5, 0.0);
                for (int i = level.getRandom().nextInt(4) + 20, i2 = 0; i2 < i; ++i2) {
                    addParticle(ParticleTypes.SMOKE, vec6, level);
                }
            }
        };
        
        default void addParticle(final SimpleParticleType particleType, final Vec3 pos, final Level level) {
            level.addParticle(particleType, pos.x(), pos.y(), pos.z(), 0.0, 0.0, 0.0);
        }
        
        void emit(final Level p0, final RandomSource p1, final BlockPos p2, final boolean p3);
    }
    
    static class SpinningMob
    {
        private static final double NONE = -1.0;
        private static final double SLOW = 200.0;
        private static final double FAST = 1000.0;
        
        private SpinningMob() {
        }
    }
}
