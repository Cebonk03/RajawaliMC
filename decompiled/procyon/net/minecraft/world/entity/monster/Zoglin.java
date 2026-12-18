// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import java.util.List;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromLookTarget;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.ai.behavior.RandomStroll;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import java.util.Set;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.schedule.Activity;
import com.mojang.serialization.Dynamic;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import com.google.common.collect.ImmutableList;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.monster.hoglin.HoglinBase;

public class Zoglin extends Monster implements HoglinBase
{
    public static final EntityDataAccessor<Boolean> DATA_BABY_ID;
    private static final int MAX_HEALTH = 40;
    private static final int ATTACK_KNOCKBACK = 1;
    private static final float KNOCKBACK_RESISTANCE = 0.6f;
    private static final int ATTACK_DAMAGE = 6;
    private static final float BABY_ATTACK_DAMAGE = 0.5f;
    private static final int ATTACK_INTERVAL = 40;
    private static final int BABY_ATTACK_INTERVAL = 15;
    private static final int ATTACK_DURATION = 200;
    private static final float MOVEMENT_SPEED_WHEN_FIGHTING = 0.3f;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING = 0.4f;
    private static final boolean DEFAULT_BABY = false;
    private int attackAnimationRemainingTicks;
    protected static final ImmutableList<? extends SensorType<? extends Sensor<? super Zoglin>>> SENSOR_TYPES;
    protected static final ImmutableList<? extends MemoryModuleType<?>> MEMORY_TYPES;
    
    public Zoglin(final EntityType<? extends Zoglin> type, final Level level) {
        super(type, level);
        super.xpReward = 5;
    }
    
    @Override
    protected Brain.Provider<Zoglin> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)Zoglin.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Zoglin>>>)Zoglin.SENSOR_TYPES);
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        final Brain<Zoglin> brain = this.brainProvider().makeBrain(dynamic);
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }
    
    private static void initCoreActivity(final Brain<Zoglin> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(new LookAtTargetSink(45, 90), new MoveToTargetSink()));
    }
    
    private static void initIdleActivity(final Brain<Zoglin> brain) {
        brain.addActivity(Activity.IDLE, 10, ImmutableList.of((BehaviorControl<? super Zoglin>)StartAttacking.create((level, zoglin) -> zoglin.findNearestValidAttackTarget(level)), SetEntityLookTargetSometimes.create(8.0f, UniformInt.of(30, 60)), (BehaviorControl<? super Zoglin>)new BehaviorControl((List<Pair<? extends BehaviorControl<? super Zoglin>, Integer>>)ImmutableList.of(Pair.of(RandomStroll.stroll(0.4f), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(SetWalkTargetFromLookTarget.create(0.4f, 3), 2), (Pair<OneShot<PathfinderMob>, Integer>)Pair.of(new DoNothing(30, 60), 1)))));
    }
    
    private static void initFightActivity(final Brain<Zoglin> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(Activity.FIGHT, 10, ImmutableList.of((BehaviorControl<? super Zoglin>)SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f), BehaviorBuilder.triggerIf(Zoglin::isAdult, MeleeAttack.create(40)), BehaviorBuilder.triggerIf(Zoglin::isBaby, MeleeAttack.create(15)), StopAttackingIfTargetInvalid.create()), MemoryModuleType.ATTACK_TARGET);
    }
    
    private Optional<? extends LivingEntity> findNearestValidAttackTarget(final ServerLevel level) {
        return this.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(NearestVisibleLivingEntities.empty()).findClosest(entity -> this.isTargetable(level, entity));
    }
    
    private boolean isTargetable(final ServerLevel level, final LivingEntity entity) {
        final EntityType<?> type = entity.getType();
        return type != EntityType.ZOGLIN && type != EntityType.CREEPER && Sensor.isEntityAttackable(level, this, entity);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Zoglin.DATA_BABY_ID, false);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (Zoglin.DATA_BABY_ID.equals(key)) {
            this.refreshDimensions();
        }
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        if (level.getRandom().nextFloat() < 0.2f) {
            this.setBaby(true);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.30000001192092896).add(Attributes.KNOCKBACK_RESISTANCE, 0.6000000238418579).add(Attributes.ATTACK_KNOCKBACK, 1.0).add(Attributes.ATTACK_DAMAGE, 6.0);
    }
    
    public boolean isAdult() {
        return !this.isBaby();
    }
    
    @Override
    public boolean doHurtTarget(final ServerLevel level, final Entity target) {
        if (target instanceof final LivingEntity livingEntity) {
            this.attackAnimationRemainingTicks = 10;
            level.broadcastEntityEvent(this, (byte)4);
            this.makeSound(SoundEvents.ZOGLIN_ATTACK);
            return HoglinBase.hurtAndThrowTarget(level, this, livingEntity);
        }
        return false;
    }
    
    @Override
    public boolean canBeLeashed() {
        return true;
    }
    
    @Override
    protected void blockedByItem(final LivingEntity entity) {
        if (!this.isBaby()) {
            HoglinBase.throwTarget(this, entity);
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        final boolean flag = super.hurtServer(level, damageSource, amount);
        if (flag) {
            final Entity entity = damageSource.getEntity();
            if (entity instanceof final LivingEntity livingEntity) {
                if (this.canAttack(livingEntity) && !BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(this, livingEntity, 4.0)) {
                    this.setAttackTarget(livingEntity);
                }
                return true;
            }
        }
        return flag;
    }
    
    private void setAttackTarget(final LivingEntity target) {
        super.brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        super.brain.setMemoryWithExpiry(MemoryModuleType.ATTACK_TARGET, target, 200L);
    }
    
    @Override
    public Brain<Zoglin> getBrain() {
        return (Brain<Zoglin>)super.getBrain();
    }
    
    protected void updateActivity() {
        final Activity activity = super.brain.getActiveNonCoreActivity().orElse(null);
        super.brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));
        final Activity activity2 = super.brain.getActiveNonCoreActivity().orElse(null);
        if (activity2 == Activity.FIGHT && activity != Activity.FIGHT) {
            this.playAngrySound();
        }
        this.setAggressive(super.brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET));
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        this.updateActivity();
    }
    
    @Override
    public void setBaby(final boolean childZombie) {
        this.getEntityData().set(Zoglin.DATA_BABY_ID, childZombie);
        if (!this.level().isClientSide() && childZombie) {
            this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(0.5);
        }
    }
    
    @Override
    public boolean isBaby() {
        return this.getEntityData().get(Zoglin.DATA_BABY_ID);
    }
    
    @Override
    public void aiStep() {
        if (this.attackAnimationRemainingTicks > 0) {
            --this.attackAnimationRemainingTicks;
        }
        super.aiStep();
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 4) {
            this.attackAnimationRemainingTicks = 10;
            this.makeSound(SoundEvents.ZOGLIN_ATTACK);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public int getAttackAnimationRemainingTicks() {
        return this.attackAnimationRemainingTicks;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        if (this.level().isClientSide()) {
            return null;
        }
        return super.brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET) ? SoundEvents.ZOGLIN_ANGRY : SoundEvents.ZOGLIN_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.ZOGLIN_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.ZOGLIN_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.ZOGLIN_STEP, 0.15f, 1.0f);
    }
    
    protected void playAngrySound() {
        this.makeSound(SoundEvents.ZOGLIN_ANGRY);
    }
    
    @Override
    public LivingEntity getTarget() {
        return this.getTargetFromBrain();
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("IsBaby", this.isBaby());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.setBaby(input.getBooleanOr("IsBaby", false));
    }
    
    static {
        DATA_BABY_ID = SynchedEntityData.defineId(Zoglin.class, EntityDataSerializers.BOOLEAN);
        SENSOR_TYPES = ImmutableList.of((SensorType<? extends Sensor<? super Zoglin>>)SensorType.NEAREST_LIVING_ENTITIES, SensorType.NEAREST_PLAYERS);
        MEMORY_TYPES = ImmutableList.of((MemoryModuleType<?>)MemoryModuleType.NEAREST_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, MemoryModuleType.LOOK_TARGET, MemoryModuleType.WALK_TARGET, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryModuleType.PATH, MemoryModuleType.ATTACK_TARGET, MemoryModuleType.ATTACK_COOLING_DOWN);
    }
}
