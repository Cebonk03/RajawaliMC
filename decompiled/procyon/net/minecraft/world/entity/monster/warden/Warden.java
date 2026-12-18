// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.warden;

import net.minecraft.core.Holder;
import net.minecraft.tags.GameEventTags;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.gameevent.EntityPositionSource;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.pathfinder.Node;
import com.universeprojects.util.thread.pathfinder.util.NodeEvaluatorGenerator;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import java.util.Optional;
import com.google.common.annotations.VisibleForTesting;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.Event;
import io.papermc.paper.event.entity.WardenAngerChangeEvent;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.effect.MobEffectUtil;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import net.minecraft.world.entity.EntitySelector;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.ai.Brain;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.Explosion;
import net.minecraft.util.RandomSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.util.Mth;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.warden.SonicBoom;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Pose;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.level.pathfinder.PathType;
import java.util.Collections;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.gameevent.DynamicGameEventListener;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.entity.monster.Monster;

public class Warden extends Monster implements VibrationSystem
{
    private static final int VIBRATION_COOLDOWN_TICKS = 40;
    private static final int TIME_TO_USE_MELEE_UNTIL_SONIC_BOOM = 200;
    private static final int MAX_HEALTH = 500;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.3f;
    private static final float KNOCKBACK_RESISTANCE = 1.0f;
    private static final float ATTACK_KNOCKBACK = 1.5f;
    private static final int ATTACK_DAMAGE = 30;
    private static final int FOLLOW_RANGE = 24;
    public static final EntityDataAccessor<Integer> CLIENT_ANGER_LEVEL;
    private static final int DARKNESS_DISPLAY_LIMIT = 200;
    private static final int DARKNESS_DURATION = 260;
    private static final int DARKNESS_RADIUS = 20;
    private static final int DARKNESS_INTERVAL = 120;
    private static final int ANGERMANAGEMENT_TICK_DELAY = 20;
    private static final int DEFAULT_ANGER = 35;
    private static final int PROJECTILE_ANGER = 10;
    private static final int ON_HURT_ANGER_BOOST = 20;
    private static final int RECENT_PROJECTILE_TICK_THRESHOLD = 100;
    private static final int TOUCH_COOLDOWN_TICKS = 20;
    private static final int DIGGING_PARTICLES_AMOUNT = 30;
    private static final float DIGGING_PARTICLES_DURATION = 4.5f;
    private static final float DIGGING_PARTICLES_OFFSET = 0.7f;
    private static final int PROJECTILE_ANGER_DISTANCE = 30;
    private int tendrilAnimation;
    private int tendrilAnimationO;
    private int heartAnimation;
    private int heartAnimationO;
    public AnimationState roarAnimationState;
    public AnimationState sniffAnimationState;
    public AnimationState emergeAnimationState;
    public AnimationState diggingAnimationState;
    public AnimationState attackAnimationState;
    public AnimationState sonicBoomAnimationState;
    private final DynamicGameEventListener<Listener> dynamicGameEventListener;
    private final User vibrationUser;
    private Data vibrationData;
    AngerManagement angerManagement;
    private boolean canApplyDarkness;
    
    public Warden(final EntityType<? extends Monster> type, final Level level) {
        super(type, level);
        this.roarAnimationState = new AnimationState();
        this.sniffAnimationState = new AnimationState();
        this.emergeAnimationState = new AnimationState();
        this.diggingAnimationState = new AnimationState();
        this.attackAnimationState = new AnimationState();
        this.sonicBoomAnimationState = new AnimationState();
        this.angerManagement = new AngerManagement(this::canTargetEntity, Collections.emptyList());
        this.canApplyDarkness = true;
        this.vibrationUser = new VibrationUser();
        this.vibrationData = new Data();
        this.dynamicGameEventListener = new DynamicGameEventListener<Listener>(new Listener(this));
        super.xpReward = 5;
        this.getNavigation().setCanFloat(true);
        this.setPathfindingMalus(PathType.UNPASSABLE_RAIL, 0.0f);
        this.setPathfindingMalus(PathType.DAMAGE_OTHER, 8.0f);
        this.setPathfindingMalus(PathType.POWDER_SNOW, 8.0f);
        this.setPathfindingMalus(PathType.LAVA, 8.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0f);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0f);
    }
    
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(final ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity, this.hasPose(Pose.EMERGING) ? 1 : 0);
    }
    
    @Override
    public void recreateFromPacket(final ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        if (packet.getData() == 1) {
            this.setPose(Pose.EMERGING);
        }
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return super.checkSpawnObstruction(level) && level.noCollision(this, this.getType().getDimensions().makeBoundingBox(this.position()));
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return 0.0f;
    }
    
    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource damageSource) {
        return (this.isDiggingOrEmerging() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) || super.isInvulnerableTo(level, damageSource);
    }
    
    boolean isDiggingOrEmerging() {
        return this.hasPose(Pose.DIGGING) || this.hasPose(Pose.EMERGING);
    }
    
    @Override
    protected boolean canRide(final Entity vehicle) {
        return false;
    }
    
    @Override
    public float getSecondsToDisableBlocking() {
        return 5.0f;
    }
    
    @Override
    protected float nextStep() {
        return super.moveDist + 0.55f;
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 500.0).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_KNOCKBACK, 1.5).add(Attributes.ATTACK_DAMAGE, 30.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }
    
    @Override
    public boolean dampensVibrations() {
        return true;
    }
    
    @Override
    public float getSoundVolume() {
        return 4.0f;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return (!this.hasPose(Pose.ROARING) && !this.isDiggingOrEmerging()) ? this.getAngerLevel().getAmbientSound() : null;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.WARDEN_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.WARDEN_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState state) {
        this.playSound(SoundEvents.WARDEN_STEP, 10.0f, 1.0f);
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        level.broadcastEntityEvent(this, (byte)4);
        this.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 10.0f, this.getVoicePitch());
        SonicBoom.setCooldown(this, 40);
        return super.doHurtTarget(level, target);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Warden.CLIENT_ANGER_LEVEL, 0);
    }
    
    public int getClientAngerLevel() {
        return super.entityData.get(Warden.CLIENT_ANGER_LEVEL);
    }
    
    private void syncClientAngerLevel() {
        super.entityData.set(Warden.CLIENT_ANGER_LEVEL, this.getActiveAnger());
    }
    
    @Override
    public void tick() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            Ticker.tick(serverLevel, this.vibrationData, this.vibrationUser);
            if (this.isPersistenceRequired() || this.requiresCustomPersistence()) {
                WardenAi.setDigCooldown(this);
            }
        }
        super.tick();
        if (this.level().isClientSide()) {
            if (super.tickCount % this.getHeartBeatDelay() == 0) {
                this.heartAnimation = 10;
                if (!this.isSilent()) {
                    this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.WARDEN_HEARTBEAT, this.getSoundSource(), 5.0f, this.getVoicePitch(), false);
                }
            }
            this.tendrilAnimationO = this.tendrilAnimation;
            if (this.tendrilAnimation > 0) {
                --this.tendrilAnimation;
            }
            this.heartAnimationO = this.heartAnimation;
            if (this.heartAnimation > 0) {
                --this.heartAnimation;
            }
            switch (this.getPose()) {
                case EMERGING: {
                    this.clientDiggingParticles(this.emergeAnimationState);
                    break;
                }
                case DIGGING: {
                    this.clientDiggingParticles(this.diggingAnimationState);
                    break;
                }
            }
        }
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        super.customServerAiStep(level);
        if (this.canApplyDarkness() && (super.tickCount + this.getId()) % 120 == 0) {
            applyDarknessAround(level, this.position(), this, 20);
        }
        if (super.tickCount % 20 == 0) {
            this.angerManagement.tick(level, this::canTargetEntity);
            this.syncClientAngerLevel();
        }
        WardenAi.updateActivity(this);
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 4) {
            this.roarAnimationState.stop();
            this.attackAnimationState.start(super.tickCount);
        }
        else if (id == 61) {
            this.tendrilAnimation = 10;
        }
        else if (id == 62) {
            this.sonicBoomAnimationState.start(super.tickCount);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    private int getHeartBeatDelay() {
        final float f = this.getClientAngerLevel() / (float)AngerLevel.ANGRY.getMinimumAnger();
        return 40 - Mth.floor(Mth.clamp(f, 0.0f, 1.0f) * 30.0f);
    }
    
    public float getTendrilAnimation(final float partialTick) {
        return Mth.lerp(partialTick, (float)this.tendrilAnimationO, (float)this.tendrilAnimation) / 10.0f;
    }
    
    public float getHeartAnimation(final float partialTick) {
        return Mth.lerp(partialTick, (float)this.heartAnimationO, (float)this.heartAnimation) / 10.0f;
    }
    
    private void clientDiggingParticles(final AnimationState animationState) {
        if (animationState.getTimeInMillis((float)super.tickCount) < 4500.0f) {
            final RandomSource random = this.getRandom();
            final BlockState blockStateOn = this.getBlockStateOn();
            if (blockStateOn.getRenderShape() != RenderShape.INVISIBLE) {
                for (int i = 0; i < 30; ++i) {
                    final double d = this.getX() + Mth.randomBetween(random, -0.7f, 0.7f);
                    final double y = this.getY();
                    final double d2 = this.getZ() + Mth.randomBetween(random, -0.7f, 0.7f);
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockStateOn), d, y, d2, 0.0, 0.0, 0.0);
                }
            }
        }
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (Entity.DATA_POSE.equals(key)) {
            switch (this.getPose()) {
                case EMERGING: {
                    this.emergeAnimationState.start(super.tickCount);
                    break;
                }
                case DIGGING: {
                    this.diggingAnimationState.start(super.tickCount);
                    break;
                }
                case ROARING: {
                    this.roarAnimationState.start(super.tickCount);
                    break;
                }
                case SNIFFING: {
                    this.sniffAnimationState.start(super.tickCount);
                    break;
                }
            }
        }
        super.onSyncedDataUpdated(key);
    }
    
    @Override
    public boolean ignoreExplosion(final Explosion explosion) {
        return this.isDiggingOrEmerging();
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return WardenAi.makeBrain(this, dynamic);
    }
    
    @Override
    public Brain<Warden> getBrain() {
        return (Brain<Warden>)super.getBrain();
    }
    
    @Override
    public void updateDynamicGameEventListener(final BiConsumer<DynamicGameEventListener<?>, ServerLevel> listenerConsumer) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            listenerConsumer.accept(this.dynamicGameEventListener, serverLevel);
        }
    }
    
    @Contract("null->false")
    public boolean canTargetEntity(final Entity entity) {
        if (entity instanceof final LivingEntity livingEntity) {
            if (this.level() == entity.level() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity) && !this.isAlliedTo(entity) && livingEntity.getType() != EntityType.ARMOR_STAND && livingEntity.getType() != EntityType.WARDEN && !livingEntity.isInvulnerable() && !livingEntity.isDeadOrDying() && this.level().getWorldBorder().isWithinBounds(livingEntity.getBoundingBox())) {
                return true;
            }
        }
        return false;
    }
    
    public static void applyDarknessAround(final ServerLevel level, final Vec3 pos, final Entity source, final int radius) {
        final MobEffectInstance mobEffectInstance = new MobEffectInstance(MobEffects.DARKNESS, 260, 0, false, false);
        MobEffectUtil.addEffectToPlayersAround(level, source, pos, radius, mobEffectInstance, 200, EntityPotionEffectEvent.Cause.WARDEN);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("anger", AngerManagement.codec(this::canTargetEntity), this.angerManagement);
        output.store("listener", Data.CODEC, this.vibrationData);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.angerManagement = input.read("anger", AngerManagement.codec(this::canTargetEntity)).orElseGet(() -> new AngerManagement(this::canTargetEntity, Collections.emptyList()));
        this.syncClientAngerLevel();
        this.vibrationData = input.read("listener", Data.CODEC).orElseGet(Data::new);
    }
    
    private void playListeningSound() {
        if (!this.hasPose(Pose.ROARING)) {
            this.playSound(this.getAngerLevel().getListeningSound(), 10.0f, this.getVoicePitch());
        }
    }
    
    public AngerLevel getAngerLevel() {
        return AngerLevel.byAnger(this.getActiveAnger());
    }
    
    private int getActiveAnger() {
        return this.angerManagement.getActiveAnger(this.getTarget());
    }
    
    public void clearAnger(final Entity entity) {
        this.angerManagement.clearAnger(entity);
    }
    
    public void increaseAngerAt(final Entity entity) {
        this.increaseAngerAt(entity, 35, true);
    }
    
    @VisibleForTesting
    public void increaseAngerAt(final Entity entity, int offset, final boolean playListeningSound) {
        if (!this.isNoAi() && this.canTargetEntity(entity)) {
            final int activeAnger = this.angerManagement.getActiveAnger(entity);
            final WardenAngerChangeEvent event = new WardenAngerChangeEvent((org.bukkit.entity.Warden)this.getBukkitEntity(), entity.getBukkitEntity(), activeAnger, Math.min(150, activeAnger + offset));
            this.level().getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                return;
            }
            offset = event.getNewAnger() - activeAnger;
            WardenAi.setDigCooldown(this);
            final boolean flag = !(this.getTarget() instanceof Player);
            final int i = this.angerManagement.increaseAnger(entity, offset);
            if (entity instanceof Player && flag && AngerLevel.byAnger(i).isAngry()) {
                this.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            }
            if (playListeningSound) {
                this.playListeningSound();
            }
        }
    }
    
    public Optional<LivingEntity> getEntityAngryAt() {
        return this.getAngerLevel().isAngry() ? this.angerManagement.getActiveEntity() : Optional.empty();
    }
    
    @Override
    public LivingEntity getTarget() {
        return this.getTargetFromBrain();
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return false;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        this.getBrain().setMemoryWithExpiry(MemoryModuleType.DIG_COOLDOWN, Unit.INSTANCE, 1200L);
        if (spawnReason == EntitySpawnReason.TRIGGERED) {
            this.setPose(Pose.EMERGING);
            this.getBrain().setMemoryWithExpiry(MemoryModuleType.IS_EMERGING, Unit.INSTANCE, WardenAi.EMERGE_DURATION);
            this.playSound(SoundEvents.WARDEN_AGITATED, 5.0f, 1.0f);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (!this.isNoAi() && !this.isDiggingOrEmerging()) {
            final Entity entity = damageSource.getEntity();
            this.increaseAngerAt(entity, AngerLevel.ANGRY.getMinimumAnger() + 20, false);
            if (super.brain.getMemory(MemoryModuleType.ATTACK_TARGET).isEmpty() && entity instanceof LivingEntity) {
                final LivingEntity livingEntity = (LivingEntity)entity;
                if (damageSource.isDirect() || this.closerThan(livingEntity, 5.0)) {
                    this.setAttackTarget(livingEntity);
                }
            }
        }
        return flag;
    }
    
    public void setAttackTarget(final LivingEntity attackTarget) {
        this.getBrain().eraseMemory(MemoryModuleType.ROAR_TARGET);
        this.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, attackTarget);
        this.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        SonicBoom.setCooldown(this, 200);
    }
    
    public EntityDimensions getDefaultDimensions(final Pose pose) {
        final EntityDimensions entityDimensions = super.getDefaultDimensions(pose);
        return this.isDiggingOrEmerging() ? EntityDimensions.fixed(entityDimensions.width(), 1.0f) : entityDimensions;
    }
    
    @Override
    public boolean isPushable() {
        return !this.isDiggingOrEmerging() && super.isPushable();
    }
    
    @Override
    protected void doPush(final Entity entity) {
        if (!this.isNoAi() && !this.getBrain().hasMemoryValue(MemoryModuleType.TOUCH_COOLDOWN)) {
            this.getBrain().setMemoryWithExpiry(MemoryModuleType.TOUCH_COOLDOWN, Unit.INSTANCE, 20L);
            this.increaseAngerAt(entity);
            WardenAi.setDisturbanceLocation(this, entity.blockPosition());
        }
        super.doPush(entity);
    }
    
    @VisibleForTesting
    public AngerManagement getAngerManagement() {
        return this.angerManagement;
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new GroundPathNavigation(this, this, level) {
            @Override
            protected PathFinder createPathFinder(final int maxVisitedNodes) {
                super.nodeEvaluator = new WalkNodeEvaluator();
                return UniverseConfig.enableAsynchronousPathfinding ? new PathFinder(this, super.nodeEvaluator, maxVisitedNodes, GroundPathNavigation.nodeEvaluatorGenerator) {
                    @Override
                    protected float distance(final Node first, final Node second) {
                        return first.distanceToXZ(second);
                    }
                } : new PathFinder(this, super.nodeEvaluator, maxVisitedNodes) {
                    @Override
                    protected float distance(final Node first, final Node second) {
                        return first.distanceToXZ(second);
                    }
                };
            }
        };
    }
    
    @Override
    public Data getVibrationData() {
        return this.vibrationData;
    }
    
    @Override
    public User getVibrationUser() {
        return this.vibrationUser;
    }
    
    public void setCanApplyDarkness(final boolean canApplyDarkness) {
        this.canApplyDarkness = canApplyDarkness;
    }
    
    public boolean canApplyDarkness() {
        return this.canApplyDarkness;
    }
    
    static {
        CLIENT_ANGER_LEVEL = SynchedEntityData.defineId(Warden.class, EntityDataSerializers.INT);
    }
    
    class VibrationUser implements User
    {
        private static final int GAME_EVENT_LISTENER_RANGE = 16;
        private final PositionSource positionSource;
        
        VibrationUser() {
            this.positionSource = new EntityPositionSource(Warden.this, Warden.this.getEyeHeight());
        }
        
        @Override
        public int getListenerRadius() {
            return 16;
        }
        
        @Override
        public PositionSource getPositionSource() {
            return this.positionSource;
        }
        
        @Override
        public TagKey<GameEvent> getListenableEvents() {
            return GameEventTags.WARDEN_CAN_LISTEN;
        }
        
        @Override
        public boolean canTriggerAvoidVibration() {
            return true;
        }
        
        @Override
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            if (!Warden.this.isNoAi() && !Warden.this.isDeadOrDying() && !Warden.this.getBrain().hasMemoryValue(MemoryModuleType.VIBRATION_COOLDOWN) && !Warden.this.isDiggingOrEmerging() && level.getWorldBorder().isWithinBounds(pos)) {
                final Entity sourceEntity = context.sourceEntity();
                if (sourceEntity instanceof final LivingEntity livingEntity) {
                    if (!Warden.this.canTargetEntity(livingEntity)) {
                        return false;
                    }
                }
                return true;
            }
            return false;
        }
        
        @Override
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final Entity entity, final Entity playerEntity, final float distance) {
            if (!Warden.this.isDeadOrDying()) {
                Warden.this.brain.setMemoryWithExpiry(MemoryModuleType.VIBRATION_COOLDOWN, Unit.INSTANCE, 40L);
                level.broadcastEntityEvent(Warden.this, (byte)61);
                Warden.this.playSound(SoundEvents.WARDEN_TENDRIL_CLICKS, 5.0f, Warden.this.getVoicePitch());
                BlockPos blockPos = pos;
                if (playerEntity != null) {
                    if (Warden.this.closerThan(playerEntity, 30.0)) {
                        if (Warden.this.getBrain().hasMemoryValue(MemoryModuleType.RECENT_PROJECTILE)) {
                            if (Warden.this.canTargetEntity(playerEntity)) {
                                blockPos = playerEntity.blockPosition();
                            }
                            Warden.this.increaseAngerAt(playerEntity);
                        }
                        else {
                            Warden.this.increaseAngerAt(playerEntity, 10, true);
                        }
                    }
                    Warden.this.getBrain().setMemoryWithExpiry(MemoryModuleType.RECENT_PROJECTILE, Unit.INSTANCE, 100L);
                }
                else {
                    Warden.this.increaseAngerAt(entity);
                }
                if (!Warden.this.getAngerLevel().isAngry()) {
                    final Optional<LivingEntity> activeEntity = Warden.this.angerManagement.getActiveEntity();
                    if (playerEntity != null || activeEntity.isEmpty() || activeEntity.get() == entity) {
                        WardenAi.setDisturbanceLocation(Warden.this, blockPos);
                    }
                }
            }
        }
    }
}
