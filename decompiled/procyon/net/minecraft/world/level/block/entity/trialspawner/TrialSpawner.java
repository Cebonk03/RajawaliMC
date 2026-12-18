// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity.trialspawner;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Mth;
import com.mojang.logging.LogUtils;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import org.bukkit.event.block.BlockDispenseLootEvent;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.function.Function;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EquipmentTable;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Position;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import java.util.UUID;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.TrialSpawnerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.Objects;
import net.minecraft.world.level.storage.ValueInput;
import org.slf4j.Logger;

public final class TrialSpawner
{
    private static final Logger LOGGER;
    public static final int DETECT_PLAYER_SPAWN_BUFFER = 40;
    private static final int DEFAULT_TARGET_COOLDOWN_LENGTH = 36000;
    private static final int DEFAULT_PLAYER_SCAN_RANGE = 14;
    private static final int MAX_MOB_TRACKING_DISTANCE = 47;
    private static final int MAX_MOB_TRACKING_DISTANCE_SQR;
    private static final float SPAWNING_AMBIENT_SOUND_CHANCE = 0.02f;
    private final TrialSpawnerStateData data;
    public FullConfig config;
    public final StateAccessor stateAccessor;
    private PlayerDetector playerDetector;
    private final PlayerDetector.EntitySelector entitySelector;
    private boolean overridePeacefulAndMobSpawnRule;
    public boolean isOminous;
    
    public TrialSpawner(final FullConfig config, final StateAccessor stateAccessor, final PlayerDetector playerDetector, final PlayerDetector.EntitySelector entitySelector) {
        this.data = new TrialSpawnerStateData();
        this.config = config;
        this.stateAccessor = stateAccessor;
        this.playerDetector = playerDetector;
        this.entitySelector = entitySelector;
    }
    
    public TrialSpawnerConfig activeConfig() {
        return this.isOminous ? this.config.ominous().value() : this.config.normal.value();
    }
    
    public TrialSpawnerConfig normalConfig() {
        return this.config.normal.value();
    }
    
    public TrialSpawnerConfig ominousConfig() {
        return this.config.ominous.value();
    }
    
    public void load(final ValueInput input) {
        final Optional<TrialSpawnerStateData.Packed> read = input.read(TrialSpawnerStateData.Packed.MAP_CODEC);
        final TrialSpawnerStateData data = this.data;
        Objects.requireNonNull(data);
        read.ifPresent(data::apply);
        this.config = input.read(FullConfig.MAP_CODEC).orElse(FullConfig.DEFAULT);
    }
    
    public void store(final ValueOutput output) {
        output.store(TrialSpawnerStateData.Packed.MAP_CODEC, this.data.pack());
        output.store(FullConfig.MAP_CODEC, this.config);
    }
    
    public void applyOminous(final ServerLevel level, final BlockPos pos) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)level.getBlockState(pos)).setValue((Property<Comparable>)TrialSpawnerBlock.OMINOUS, true), 3);
        level.levelEvent(3020, pos, 1);
        this.isOminous = true;
        this.data.resetAfterBecomingOminous(this, level);
    }
    
    public void removeOminous(final ServerLevel level, final BlockPos pos) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)level.getBlockState(pos)).setValue((Property<Comparable>)TrialSpawnerBlock.OMINOUS, false), 3);
        this.isOminous = false;
    }
    
    public boolean isOminous() {
        return this.isOminous;
    }
    
    public int getTargetCooldownLength() {
        return this.config.targetCooldownLength;
    }
    
    public int getRequiredPlayerRange() {
        return this.config.requiredPlayerRange;
    }
    
    public TrialSpawnerState getState() {
        return this.stateAccessor.getState();
    }
    
    public TrialSpawnerStateData getStateData() {
        return this.data;
    }
    
    public void setState(final Level level, final TrialSpawnerState state) {
        this.stateAccessor.setState(level, state);
    }
    
    public void markUpdated() {
        this.stateAccessor.markUpdated();
    }
    
    public PlayerDetector getPlayerDetector() {
        return this.playerDetector;
    }
    
    public PlayerDetector.EntitySelector getEntitySelector() {
        return this.entitySelector;
    }
    
    public boolean canSpawnInLevel(final ServerLevel level) {
        return level.getGameRules().get(GameRules.SPAWNER_BLOCKS_WORK) && (this.overridePeacefulAndMobSpawnRule || (level.getDifficulty() != Difficulty.PEACEFUL && level.getGameRules().get(GameRules.SPAWN_MOBS)));
    }
    
    public Optional<UUID> spawnMob(final ServerLevel level, final BlockPos pos) {
        final RandomSource random = level.getRandom();
        final SpawnData nextSpawnData = this.data.getOrCreateNextSpawnData(this, level.getRandom());
        Optional var24;
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(() -> "spawner@" + String.valueOf(pos), TrialSpawner.LOGGER)) {
            final ValueInput valueInput = TagValueInput.create(scopedCollector, level.registryAccess(), nextSpawnData.entityToSpawn());
            final Optional<EntityType<?>> optional = EntityType.by(valueInput);
            if (optional.isEmpty()) {
                final Optional<Object> empty = Optional.empty();
                scopedCollector.close();
                return (Optional<UUID>)empty;
            }
            final Vec3 vec3 = valueInput.read("Pos", Vec3.CODEC).orElseGet(() -> {
                final TrialSpawnerConfig trialSpawnerConfig = this.activeConfig();
                return new Vec3(pos.getX() + (random.nextDouble() - random.nextDouble()) * trialSpawnerConfig.spawnRange() + 0.5, pos.getY() + random.nextInt(3) - 1, pos.getZ() + (random.nextDouble() - random.nextDouble()) * trialSpawnerConfig.spawnRange() + 0.5);
            });
            if (!level.noCollision(optional.get().getSpawnAABB(vec3.x, vec3.y, vec3.z))) {
                final Optional<Object> empty2 = Optional.empty();
                scopedCollector.close();
                return (Optional<UUID>)empty2;
            }
            if (!inLineOfSight(level, pos.getCenter(), vec3)) {
                final Optional<Object> empty3 = Optional.empty();
                scopedCollector.close();
                return (Optional<UUID>)empty3;
            }
            final BlockPos blockPos = BlockPos.containing(vec3);
            if (!SpawnPlacements.checkSpawnRules(optional.get(), level, EntitySpawnReason.TRIAL_SPAWNER, blockPos, level.getRandom())) {
                final Optional<Object> empty4 = Optional.empty();
                scopedCollector.close();
                return (Optional<UUID>)empty4;
            }
            if (nextSpawnData.getCustomSpawnRules().isPresent()) {
                final SpawnData.CustomSpawnRules customSpawnRules = nextSpawnData.getCustomSpawnRules().get();
                if (!customSpawnRules.isValidPosition(blockPos, level)) {
                    final Optional<Object> empty5 = Optional.empty();
                    scopedCollector.close();
                    return (Optional<UUID>)empty5;
                }
            }
            final Entity entity = EntityType.loadEntityRecursive(valueInput, level, EntitySpawnReason.TRIAL_SPAWNER, entity1 -> {
                entity1.snapTo(vec3.x, vec3.y, vec3.z, random.nextFloat() * 360.0f, 0.0f);
                return entity1;
            });
            if (entity == null) {
                final Optional<Object> empty6 = Optional.empty();
                scopedCollector.close();
                return (Optional<UUID>)empty6;
            }
            if (entity instanceof final Mob mob) {
                if (!mob.checkSpawnObstruction(level)) {
                    final Optional<Object> empty7 = Optional.empty();
                    scopedCollector.close();
                    return (Optional<UUID>)empty7;
                }
                final boolean flag = nextSpawnData.getEntityToSpawn().size() == 1 && nextSpawnData.getEntityToSpawn().getString("id").isPresent();
                if (flag) {
                    mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), EntitySpawnReason.TRIAL_SPAWNER, null);
                }
                mob.setPersistenceRequired();
                final Optional<EquipmentTable> equipment = nextSpawnData.getEquipment();
                final Mob obj = mob;
                Objects.requireNonNull(obj);
                equipment.ifPresent(obj::equip);
            }
            entity.spawnedViaMobSpawner = true;
            entity.spawnReason = CreatureSpawnEvent.SpawnReason.TRIAL_SPAWNER;
            if (CraftEventFactory.callTrialSpawnerSpawnEvent(entity, pos).isCancelled()) {
                final Optional<Object> empty8 = Optional.empty();
                scopedCollector.close();
                return (Optional<UUID>)empty8;
            }
            if (!level.tryAddFreshEntityWithPassengers(entity, CreatureSpawnEvent.SpawnReason.TRIAL_SPAWNER)) {
                final Optional<Object> empty9 = Optional.empty();
                scopedCollector.close();
                return (Optional<UUID>)empty9;
            }
            final FlameParticle flameParticle = this.isOminous ? FlameParticle.OMINOUS : FlameParticle.NORMAL;
            level.levelEvent(3011, pos, flameParticle.encode());
            level.levelEvent(3012, blockPos, flameParticle.encode());
            level.gameEvent(entity, GameEvent.ENTITY_PLACE, blockPos);
            var24 = Optional.of(entity.getUUID());
        }
        return var24;
    }
    
    public void ejectReward(final ServerLevel level, final BlockPos pos, final ResourceKey<LootTable> lootTable) {
        final LootTable sourceLootTable;
        final LootTable lootTable2 = sourceLootTable = level.getServer().reloadableRegistries().getLootTable(lootTable);
        final LootParams lootParams = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        ObjectArrayList<ItemStack> randomItems = lootTable2.getRandomItems(lootParams);
        if (!randomItems.isEmpty()) {
            final BlockDispenseLootEvent spawnerDispenseLootEvent = CraftEventFactory.callBlockDispenseLootEvent(level, pos, null, randomItems, sourceLootTable);
            if (spawnerDispenseLootEvent.isCancelled()) {
                return;
            }
            randomItems = new ObjectArrayList<ItemStack>((Collection<? extends ItemStack>)spawnerDispenseLootEvent.getDispensedLoot().stream().map((Function<? super Object, ?>)CraftItemStack::asNMSCopy).toList());
            for (final ItemStack itemStack : randomItems) {
                DefaultDispenseItemBehavior.spawnItem(level, itemStack, 2, Direction.UP, Vec3.atBottomCenterOf(pos).relative(Direction.UP, 1.2));
            }
            level.levelEvent(3014, pos, 0);
        }
    }
    
    public void tickClient(final Level level, final BlockPos pos, final boolean isOminous) {
        final TrialSpawnerState state = this.getState();
        state.emitParticles(level, pos, isOminous);
        if (state.hasSpinningMob()) {
            final double d = (double)Math.max(0L, this.data.nextMobSpawnsAt - level.getGameTime());
            this.data.oSpin = this.data.spin;
            this.data.spin = (this.data.spin + state.spinningMobSpeed() / (d + 200.0)) % 360.0;
        }
        if (state.isCapableOfSpawning()) {
            final RandomSource random = level.getRandom();
            if (random.nextFloat() <= 0.02f) {
                final SoundEvent soundEvent = isOminous ? SoundEvents.TRIAL_SPAWNER_AMBIENT_OMINOUS : SoundEvents.TRIAL_SPAWNER_AMBIENT;
                level.playLocalSound(pos, soundEvent, SoundSource.BLOCKS, random.nextFloat() * 0.25f + 0.75f, random.nextFloat() + 0.5f, false);
            }
        }
    }
    
    public void tickServer(final ServerLevel level, final BlockPos pos, final boolean isOminous) {
        this.isOminous = isOminous;
        final TrialSpawnerState state = this.getState();
        if (this.data.currentMobs.removeIf(mob -> shouldMobBeUntracked(level, pos, mob))) {
            this.data.nextMobSpawnsAt = level.getGameTime() + this.activeConfig().ticksBetweenSpawn();
        }
        final TrialSpawnerState trialSpawnerState = state.tickAndGetNext(pos, this, level);
        if (trialSpawnerState != state) {
            this.setState(level, trialSpawnerState);
        }
    }
    
    private static boolean shouldMobBeUntracked(final ServerLevel level, final BlockPos pos, final UUID uuid) {
        final Entity entity = level.getEntity(uuid);
        return entity == null || !entity.isAlive() || !entity.level().dimension().equals(level.dimension()) || entity.blockPosition().distSqr(pos) > TrialSpawner.MAX_MOB_TRACKING_DISTANCE_SQR;
    }
    
    private static boolean inLineOfSight(final Level level, final Vec3 spawnerPos, final Vec3 mobPos) {
        final BlockHitResult blockHitResult = level.clip(new ClipContext(mobPos, spawnerPos, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return blockHitResult.getBlockPos().equals(BlockPos.containing(spawnerPos)) || blockHitResult.getType() == HitResult.Type.MISS;
    }
    
    public static void addSpawnParticles(final Level level, final BlockPos pos, final RandomSource random, final SimpleParticleType particleType) {
        for (int i = 0; i < 20; ++i) {
            final double d = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            final double d2 = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            final double d3 = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            level.addParticle(ParticleTypes.SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
            level.addParticle(particleType, d, d2, d3, 0.0, 0.0, 0.0);
        }
    }
    
    public static void addBecomeOminousParticles(final Level level, final BlockPos pos, final RandomSource random) {
        for (int i = 0; i < 20; ++i) {
            final double d = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            final double d2 = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            final double d3 = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
            final double d4 = random.nextGaussian() * 0.02;
            final double d5 = random.nextGaussian() * 0.02;
            final double d6 = random.nextGaussian() * 0.02;
            level.addParticle(ParticleTypes.TRIAL_OMEN, d, d2, d3, d4, d5, d6);
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, d, d2, d3, d4, d5, d6);
        }
    }
    
    public static void addDetectPlayerParticles(final Level level, final BlockPos pos, final RandomSource random, final int type, final ParticleOptions particle) {
        for (int i = 0; i < 30 + Math.min(type, 10) * 5; ++i) {
            final double d = (2.0f * random.nextFloat() - 1.0f) * 0.65;
            final double d2 = (2.0f * random.nextFloat() - 1.0f) * 0.65;
            final double d3 = pos.getX() + 0.5 + d;
            final double d4 = pos.getY() + 0.1 + random.nextFloat() * 0.8;
            final double d5 = pos.getZ() + 0.5 + d2;
            level.addParticle(particle, d3, d4, d5, 0.0, 0.0, 0.0);
        }
    }
    
    public static void addEjectItemParticles(final Level level, final BlockPos pos, final RandomSource random) {
        for (int i = 0; i < 20; ++i) {
            final double d = pos.getX() + 0.4 + random.nextDouble() * 0.2;
            final double d2 = pos.getY() + 0.4 + random.nextDouble() * 0.2;
            final double d3 = pos.getZ() + 0.4 + random.nextDouble() * 0.2;
            final double d4 = random.nextGaussian() * 0.02;
            final double d5 = random.nextGaussian() * 0.02;
            final double d6 = random.nextGaussian() * 0.02;
            level.addParticle(ParticleTypes.SMALL_FLAME, d, d2, d3, d4, d5, d6 * 0.25);
            level.addParticle(ParticleTypes.SMOKE, d, d2, d3, d4, d5, d6);
        }
    }
    
    public void overrideEntityToSpawn(final EntityType<?> entityType, final Level level) {
        this.data.reset();
        this.config = this.config.overrideEntity(entityType);
        this.setState(level, TrialSpawnerState.INACTIVE);
    }
    
    @Deprecated(forRemoval = true)
    @VisibleForTesting
    public void setPlayerDetector(final PlayerDetector playerDetector) {
        this.playerDetector = playerDetector;
    }
    
    @Deprecated(forRemoval = true)
    @VisibleForTesting
    public void overridePeacefulAndMobSpawnRule() {
        this.overridePeacefulAndMobSpawnRule = true;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        MAX_MOB_TRACKING_DISTANCE_SQR = Mth.square(47);
    }
    
    public enum FlameParticle
    {
        NORMAL(ParticleTypes.FLAME), 
        OMINOUS(ParticleTypes.SOUL_FIRE_FLAME);
        
        public final SimpleParticleType particleType;
        
        private FlameParticle(final SimpleParticleType particleType) {
            this.particleType = particleType;
        }
        
        public static FlameParticle decode(final int id) {
            final FlameParticle[] flameParticles = values();
            return (id <= flameParticles.length && id >= 0) ? flameParticles[id] : FlameParticle.NORMAL;
        }
        
        public int encode() {
            return this.ordinal();
        }
    }
    
    record FullConfig(Holder<TrialSpawnerConfig> normal, Holder<TrialSpawnerConfig> ominous, int targetCooldownLength, int requiredPlayerRange) {
        public static final MapCodec<FullConfig> MAP_CODEC;
        public static final FullConfig DEFAULT;
        
        public FullConfig overrideEntity(final EntityType<?> entity) {
            return new FullConfig(Holder.direct(this.normal.value().withSpawning(entity)), Holder.direct(this.ominous.value().withSpawning(entity)), this.targetCooldownLength, this.requiredPlayerRange);
        }
        
        public FullConfig overrideTargetCooldownLength(final int targetCooldownLength) {
            return new FullConfig(this.normal, this.ominous, targetCooldownLength, this.requiredPlayerRange);
        }
        
        public FullConfig overrideRequiredPlayerRange(final int requiredPlayerRange) {
            return new FullConfig(this.normal, this.ominous, this.targetCooldownLength, requiredPlayerRange);
        }
        
        public FullConfig overrideConfigs(final Holder<TrialSpawnerConfig> normal, final Holder<TrialSpawnerConfig> ominous) {
            return new FullConfig(normal, ominous, this.targetCooldownLength, this.requiredPlayerRange);
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TrialSpawnerConfig.CODEC.optionalFieldOf("normal_config", Holder.direct(TrialSpawnerConfig.DEFAULT)).forGetter(FullConfig::normal), TrialSpawnerConfig.CODEC.optionalFieldOf("ominous_config", Holder.direct(TrialSpawnerConfig.DEFAULT)).forGetter(FullConfig::ominous), ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("target_cooldown_length", 36000).forGetter(FullConfig::targetCooldownLength), Codec.intRange(1, 128).optionalFieldOf("required_player_range", 14).forGetter(FullConfig::requiredPlayerRange)).apply(instance, FullConfig::new));
            DEFAULT = new FullConfig(Holder.direct(TrialSpawnerConfig.DEFAULT), Holder.direct(TrialSpawnerConfig.DEFAULT), 36000, 14);
        }
    }
    
    public interface StateAccessor
    {
        void setState(final Level p0, final TrialSpawnerState p1);
        
        TrialSpawnerState getState();
        
        void markUpdated();
    }
}
