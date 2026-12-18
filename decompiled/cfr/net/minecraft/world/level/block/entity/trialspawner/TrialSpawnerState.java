/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity.trialspawner;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerConfig;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerStateData;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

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

    private TrialSpawnerState(String name, int lightLevel, ParticleEmission particleEmission, double spinningMobSpeed, boolean isCapableOfSpawning) {
        this.name = name;
        this.lightLevel = lightLevel;
        this.particleEmission = particleEmission;
        this.spinningMobSpeed = spinningMobSpeed;
        this.isCapableOfSpawning = isCapableOfSpawning;
    }

    TrialSpawnerState tickAndGetNext(BlockPos pos, TrialSpawner spawner, ServerLevel level) {
        TrialSpawnerStateData stateData = spawner.getStateData();
        TrialSpawnerConfig trialSpawnerConfig = spawner.activeConfig();
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> {
                if (stateData.getOrCreateDisplayEntity(spawner, level, WAITING_FOR_PLAYERS) == null) {
                    yield this;
                }
                yield WAITING_FOR_PLAYERS;
            }
            case 1 -> {
                if (!spawner.canSpawnInLevel(level)) {
                    stateData.resetStatistics();
                    yield this;
                }
                if (!stateData.hasMobToSpawn(spawner, level.random)) {
                    yield INACTIVE;
                }
                stateData.tryDetectPlayers(level, pos, spawner);
                if (stateData.detectedPlayers.isEmpty()) {
                    yield this;
                }
                yield ACTIVE;
            }
            case 2 -> {
                if (!spawner.canSpawnInLevel(level)) {
                    stateData.resetStatistics();
                    yield WAITING_FOR_PLAYERS;
                }
                if (!stateData.hasMobToSpawn(spawner, level.random)) {
                    yield INACTIVE;
                }
                int i = stateData.countAdditionalPlayers(pos);
                stateData.tryDetectPlayers(level, pos, spawner);
                if (spawner.isOminous()) {
                    this.spawnOminousOminousItemSpawner(level, pos, spawner);
                }
                if (stateData.hasFinishedSpawningAllMobs(trialSpawnerConfig, i)) {
                    if (stateData.haveAllCurrentMobsDied()) {
                        stateData.cooldownEndsAt = level.getGameTime() + (long)spawner.getTargetCooldownLength();
                        stateData.totalMobsSpawned = 0;
                        stateData.nextMobSpawnsAt = 0L;
                        yield WAITING_FOR_REWARD_EJECTION;
                    }
                } else if (stateData.isReadyToSpawnNextMob(level, trialSpawnerConfig, i)) {
                    spawner.spawnMob(level, pos).ifPresent(uuid -> {
                        stateData.currentMobs.add((UUID)uuid);
                        ++stateData.totalMobsSpawned;
                        stateData.nextMobSpawnsAt = level.getGameTime() + (long)trialSpawnerConfig.ticksBetweenSpawn();
                        trialSpawnerConfig.spawnPotentialsDefinition().getRandom(level.getRandom()).ifPresent(spawnData -> {
                            stateData.nextSpawnData = Optional.of(spawnData);
                            spawner.markUpdated();
                        });
                    });
                }
                yield this;
            }
            case 3 -> {
                if (stateData.isReadyToOpenShutter(level, 40.0f, spawner.getTargetCooldownLength())) {
                    level.playSound(null, pos, SoundEvents.TRIAL_SPAWNER_OPEN_SHUTTER, SoundSource.BLOCKS);
                    yield EJECTING_REWARD;
                }
                yield this;
            }
            case 4 -> {
                if (!stateData.isReadyToEjectItems(level, TIME_BETWEEN_EACH_EJECTION, spawner.getTargetCooldownLength())) {
                    yield this;
                }
                if (stateData.detectedPlayers.isEmpty()) {
                    level.playSound(null, pos, SoundEvents.TRIAL_SPAWNER_CLOSE_SHUTTER, SoundSource.BLOCKS);
                    stateData.ejectingLootTable = Optional.empty();
                    yield COOLDOWN;
                }
                if (stateData.ejectingLootTable.isEmpty()) {
                    stateData.ejectingLootTable = trialSpawnerConfig.lootTablesToEject().getRandom(level.getRandom());
                }
                stateData.ejectingLootTable.ifPresent(resourceKey -> spawner.ejectReward(level, pos, (ResourceKey<LootTable>)resourceKey));
                stateData.detectedPlayers.remove(stateData.detectedPlayers.iterator().next());
                yield this;
            }
            case 5 -> {
                stateData.tryDetectPlayers(level, pos, spawner);
                if (!stateData.detectedPlayers.isEmpty()) {
                    stateData.totalMobsSpawned = 0;
                    stateData.nextMobSpawnsAt = 0L;
                    yield ACTIVE;
                }
                if (stateData.isCooldownFinished(level)) {
                    spawner.removeOminous(level, pos);
                    stateData.reset();
                    yield WAITING_FOR_PLAYERS;
                }
                yield this;
            }
        };
    }

    private void spawnOminousOminousItemSpawner(ServerLevel level, BlockPos pos, TrialSpawner spawner) {
        TrialSpawnerConfig trialSpawnerConfig;
        TrialSpawnerStateData stateData = spawner.getStateData();
        ItemStack itemStack = stateData.getDispensingItems(level, trialSpawnerConfig = spawner.activeConfig(), pos).getRandom(level.random).orElse(ItemStack.EMPTY);
        if (!itemStack.isEmpty() && this.timeToSpawnItemSpawner(level, stateData)) {
            TrialSpawnerState.calculatePositionToSpawnSpawner(level, pos, spawner, stateData).ifPresent(vec3 -> {
                OminousItemSpawner ominousItemSpawner = OminousItemSpawner.create(level, itemStack);
                ominousItemSpawner.snapTo((Vec3)vec3);
                level.addFreshEntity(ominousItemSpawner);
                float f = (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2f + 1.0f;
                level.playSound(null, BlockPos.containing(vec3), SoundEvents.TRIAL_SPAWNER_SPAWN_ITEM_BEGIN, SoundSource.BLOCKS, 1.0f, f);
                stateData.cooldownEndsAt = level.getGameTime() + spawner.ominousConfig().ticksBetweenItemSpawners();
            });
        }
    }

    private static Optional<Vec3> calculatePositionToSpawnSpawner(ServerLevel level, BlockPos pos, TrialSpawner spawner, TrialSpawnerStateData data) {
        ArrayList<Player> list = new ArrayList<Player>();
        for (UUID uuid : data.detectedPlayers) {
            Player player = level.getPlayerByUUID(uuid);
            if (player == null || player.isCreative() || player.isSpectator() || !player.isAlive() || !(player.distanceToSqr(pos.getCenter()) <= (double)Mth.square(spawner.getRequiredPlayerRange()))) continue;
            list.add(player);
        }
        if (list.isEmpty()) {
            return Optional.empty();
        }
        Entity entity = TrialSpawnerState.selectEntityToSpawnItemAbove(list, data.currentMobs, spawner, pos, level);
        return entity == null ? Optional.empty() : TrialSpawnerState.calculatePositionAbove(entity, level);
    }

    private static Optional<Vec3> calculatePositionAbove(Entity entity, ServerLevel level) {
        Vec3 vec31;
        Vec3 vec3 = entity.position();
        BlockHitResult blockHitResult = level.clip(new ClipContext(vec3, vec31 = vec3.relative(Direction.UP, entity.getBbHeight() + 2.0f + (float)level.random.nextInt(4)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        Vec3 vec32 = blockHitResult.getBlockPos().getCenter().relative(Direction.DOWN, 1.0);
        BlockPos blockPos = BlockPos.containing(vec32);
        return !level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty() ? Optional.empty() : Optional.of(vec32);
    }

    private static @Nullable Entity selectEntityToSpawnItemAbove(List<Player> player, Set<UUID> currentMobs, TrialSpawner spawner, BlockPos pos, ServerLevel level) {
        List<Entity> list;
        Stream<Entity> stream = currentMobs.stream().map(level::getEntity).filter(Objects::nonNull).filter(entity -> entity.isAlive() && entity.distanceToSqr(pos.getCenter()) <= (double)Mth.square(spawner.getRequiredPlayerRange()));
        List<Entity> list2 = list = level.random.nextBoolean() ? stream.toList() : player;
        if (list.isEmpty()) {
            return null;
        }
        return list.size() == 1 ? list.getFirst() : Util.getRandom(list, level.random);
    }

    private boolean timeToSpawnItemSpawner(ServerLevel level, TrialSpawnerStateData data) {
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

    public void emitParticles(Level level, BlockPos pos, boolean isOminous) {
        this.particleEmission.emit(level, level.getRandom(), pos, isOminous);
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    static {
        TIME_BETWEEN_EACH_EJECTION = Mth.floor(30.0f);
    }

    static interface ParticleEmission {
        public static final ParticleEmission NONE = (level, random, pos, isOminous) -> {};
        public static final ParticleEmission SMALL_FLAMES = (level, random, pos, isOminous) -> {
            if (random.nextInt(2) == 0) {
                Vec3 vec3 = pos.getCenter().offsetRandom(random, 0.9f);
                ParticleEmission.addParticle(isOminous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMALL_FLAME, vec3, level);
            }
        };
        public static final ParticleEmission FLAMES_AND_SMOKE = (level, random, pos, isOminous) -> {
            Vec3 vec3 = pos.getCenter().offsetRandom(random, 1.0f);
            ParticleEmission.addParticle(ParticleTypes.SMOKE, vec3, level);
            ParticleEmission.addParticle(isOminous ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.FLAME, vec3, level);
        };
        public static final ParticleEmission SMOKE_INSIDE_AND_TOP_FACE = (level, random, pos, isOminous) -> {
            Vec3 vec3 = pos.getCenter().offsetRandom(random, 0.9f);
            if (random.nextInt(3) == 0) {
                ParticleEmission.addParticle(ParticleTypes.SMOKE, vec3, level);
            }
            if (level.getGameTime() % 20L == 0L) {
                Vec3 vec31 = pos.getCenter().add(0.0, 0.5, 0.0);
                int i = level.getRandom().nextInt(4) + 20;
                for (int i1 = 0; i1 < i; ++i1) {
                    ParticleEmission.addParticle(ParticleTypes.SMOKE, vec31, level);
                }
            }
        };

        private static void addParticle(SimpleParticleType particleType, Vec3 pos, Level level) {
            level.addParticle(particleType, pos.x(), pos.y(), pos.z(), 0.0, 0.0, 0.0);
        }

        public void emit(Level var1, RandomSource var2, BlockPos var3, boolean var4);
    }

    static class SpinningMob {
        private static final double NONE = -1.0;
        private static final double SLOW = 200.0;
        private static final double FAST = 1000.0;
        private static transient /* synthetic */ String nFGoKHkUbd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private SpinningMob() {
        }
    }

    static class LightLevel {
        private static final int UNLIT = 0;
        private static final int HALF_LIT = 4;
        private static final int LIT = 8;
        private static transient /* synthetic */ String zSavvGJcdq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        private LightLevel() {
        }
    }
}

