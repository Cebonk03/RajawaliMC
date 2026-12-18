// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Guardian extends Monster
{
    protected static final int ATTACK_TIME = 80;
    public static final EntityDataAccessor<Boolean> DATA_ID_MOVING;
    public static final EntityDataAccessor<Integer> DATA_ID_ATTACK_TARGET;
    private float clientSideTailAnimation;
    private float clientSideTailAnimationO;
    private float clientSideTailAnimationSpeed;
    private float clientSideSpikesAnimation;
    private float clientSideSpikesAnimationO;
    private LivingEntity clientSideCachedAttackTarget;
    private int clientSideAttackTime;
    private boolean clientSideTouchedGround;
    public RandomStrollGoal randomStrollGoal;
    public GuardianAttackGoal guardianAttackGoal;
    
    public Guardian(final EntityType<? extends Guardian> type, final Level level) {
        super(type, level);
        super.xpReward = 10;
        this.setPathfindingMalus(PathType.WATER, 0.0f);
        super.moveControl = new GuardianMoveControl(this);
        this.clientSideTailAnimation = super.random.nextFloat();
        this.clientSideTailAnimationO = this.clientSideTailAnimation;
    }
    
    @Override
    protected void registerGoals() {
        final MoveTowardsRestrictionGoal moveTowardsRestrictionGoal = new MoveTowardsRestrictionGoal(this, 1.0);
        this.randomStrollGoal = new RandomStrollGoal(this, 1.0, 80);
        super.goalSelector.addGoal(4, this.guardianAttackGoal = new GuardianAttackGoal(this));
        super.goalSelector.addGoal(5, moveTowardsRestrictionGoal);
        super.goalSelector.addGoal(7, this.randomStrollGoal);
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Guardian.class, 12.0f, 0.01f));
        super.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        this.randomStrollGoal.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        moveTowardsRestrictionGoal.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        super.targetSelector.addGoal(1, new NearestAttackableTargetGoal<Object>(this, LivingEntity.class, 10, true, false, new GuardianAttackSelector(this)));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.MAX_HEALTH, 30.0);
    }
    
    @Override
    protected PathNavigation createNavigation(final Level level) {
        return new WaterBoundPathNavigation(this, level);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Guardian.DATA_ID_MOVING, false);
        builder.define(Guardian.DATA_ID_ATTACK_TARGET, 0);
    }
    
    public boolean isMoving() {
        return super.entityData.get(Guardian.DATA_ID_MOVING);
    }
    
    void setMoving(final boolean moving) {
        super.entityData.set(Guardian.DATA_ID_MOVING, moving);
    }
    
    public int getAttackDuration() {
        return 80;
    }
    
    public void setActiveAttackTarget(final int activeAttackTargetId) {
        super.entityData.set(Guardian.DATA_ID_ATTACK_TARGET, activeAttackTargetId);
    }
    
    public boolean hasActiveAttackTarget() {
        return super.entityData.get(Guardian.DATA_ID_ATTACK_TARGET) != 0;
    }
    
    public LivingEntity getActiveAttackTarget() {
        if (!this.hasActiveAttackTarget()) {
            return null;
        }
        if (!this.level().isClientSide()) {
            return this.getTarget();
        }
        if (this.clientSideCachedAttackTarget != null) {
            return this.clientSideCachedAttackTarget;
        }
        final Entity entity = this.level().getEntity(super.entityData.get(Guardian.DATA_ID_ATTACK_TARGET));
        if (entity instanceof final LivingEntity livingEntity) {
            return this.clientSideCachedAttackTarget = livingEntity;
        }
        return null;
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (Guardian.DATA_ID_ATTACK_TARGET.equals(key)) {
            this.clientSideAttackTime = 0;
            this.clientSideCachedAttackTarget = null;
        }
    }
    
    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.GUARDIAN_AMBIENT : SoundEvents.GUARDIAN_AMBIENT_LAND;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return this.isInWater() ? SoundEvents.GUARDIAN_HURT : SoundEvents.GUARDIAN_HURT_LAND;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return this.isInWater() ? SoundEvents.GUARDIAN_DEATH : SoundEvents.GUARDIAN_DEATH_LAND;
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return level.getFluidState(pos).is(FluidTags.WATER) ? (10.0f + level.getPathfindingCostFromLightLevels(pos)) : super.getWalkTargetValue(pos, level);
    }
    
    @Override
    public void aiStep() {
        if (this.isAlive()) {
            if (this.level().isClientSide()) {
                this.clientSideTailAnimationO = this.clientSideTailAnimation;
                if (!this.isInWater()) {
                    this.clientSideTailAnimationSpeed = 2.0f;
                    final Vec3 deltaMovement = this.getDeltaMovement();
                    if (deltaMovement.y > 0.0 && this.clientSideTouchedGround && !this.isSilent()) {
                        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), this.getFlopSound(), this.getSoundSource(), 1.0f, 1.0f, false);
                    }
                    this.clientSideTouchedGround = (deltaMovement.y < 0.0 && this.level().loadedAndEntityCanStandOn(this.blockPosition().below(), this));
                }
                else if (this.isMoving()) {
                    if (this.clientSideTailAnimationSpeed < 0.5f) {
                        this.clientSideTailAnimationSpeed = 4.0f;
                    }
                    else {
                        this.clientSideTailAnimationSpeed += (0.5f - this.clientSideTailAnimationSpeed) * 0.1f;
                    }
                }
                else {
                    this.clientSideTailAnimationSpeed += (0.125f - this.clientSideTailAnimationSpeed) * 0.2f;
                }
                this.clientSideTailAnimation += this.clientSideTailAnimationSpeed;
                this.clientSideSpikesAnimationO = this.clientSideSpikesAnimation;
                if (!this.isInWater()) {
                    this.clientSideSpikesAnimation = super.random.nextFloat();
                }
                else if (this.isMoving()) {
                    this.clientSideSpikesAnimation += (0.0f - this.clientSideSpikesAnimation) * 0.25f;
                }
                else {
                    this.clientSideSpikesAnimation += (1.0f - this.clientSideSpikesAnimation) * 0.06f;
                }
                if (this.isMoving() && this.isInWater()) {
                    final Vec3 deltaMovement = this.getViewVector(0.0f);
                    for (int i = 0; i < 2; ++i) {
                        this.level().addParticle(ParticleTypes.BUBBLE, this.getRandomX(0.5) - deltaMovement.x * 1.5, this.getRandomY() - deltaMovement.y * 1.5, this.getRandomZ(0.5) - deltaMovement.z * 1.5, 0.0, 0.0, 0.0);
                    }
                }
                if (this.hasActiveAttackTarget()) {
                    if (this.clientSideAttackTime < this.getAttackDuration()) {
                        ++this.clientSideAttackTime;
                    }
                    final LivingEntity activeAttackTarget = this.getActiveAttackTarget();
                    if (activeAttackTarget != null) {
                        this.getLookControl().setLookAt(activeAttackTarget, 90.0f, 90.0f);
                        this.getLookControl().tick();
                        final double d = this.getAttackAnimationScale(0.0f);
                        double d2 = activeAttackTarget.getX() - this.getX();
                        double d3 = activeAttackTarget.getY(0.5) - this.getEyeY();
                        double d4 = activeAttackTarget.getZ() - this.getZ();
                        final double squareRoot = Math.sqrt(d2 * d2 + d3 * d3 + d4 * d4);
                        d2 /= squareRoot;
                        d3 /= squareRoot;
                        d4 /= squareRoot;
                        double randomDouble = super.random.nextDouble();
                        while (randomDouble < squareRoot) {
                            randomDouble += 1.8 - d + super.random.nextDouble() * (1.7 - d);
                            this.level().addParticle(ParticleTypes.BUBBLE, this.getX() + d2 * randomDouble, this.getEyeY() + d3 * randomDouble, this.getZ() + d4 * randomDouble, 0.0, 0.0, 0.0);
                        }
                    }
                }
            }
            if (this.isInWater()) {
                this.setAirSupply(300);
            }
            else if (this.onGround()) {
                this.setDeltaMovement(this.getDeltaMovement().add((super.random.nextFloat() * 2.0f - 1.0f) * 0.4f, 0.5, (super.random.nextFloat() * 2.0f - 1.0f) * 0.4f));
                this.setYRot(super.random.nextFloat() * 360.0f);
                this.setOnGround(false);
                super.needsSync = true;
            }
            if (this.hasActiveAttackTarget()) {
                this.setYRot(super.yHeadRot);
            }
        }
        super.aiStep();
    }
    
    protected SoundEvent getFlopSound() {
        return SoundEvents.GUARDIAN_FLOP;
    }
    
    public float getTailAnimation(final float partialTick) {
        return Mth.lerp(partialTick, this.clientSideTailAnimationO, this.clientSideTailAnimation);
    }
    
    public float getSpikesAnimation(final float partialTick) {
        return Mth.lerp(partialTick, this.clientSideSpikesAnimationO, this.clientSideSpikesAnimation);
    }
    
    public float getAttackAnimationScale(final float partialTick) {
        return (this.clientSideAttackTime + partialTick) / this.getAttackDuration();
    }
    
    public float getClientSideAttackTime() {
        return (float)this.clientSideAttackTime;
    }
    
    @Override
    public boolean checkSpawnObstruction(final LevelReader level) {
        return level.isUnobstructed(this);
    }
    
    public static boolean checkGuardianSpawnRules(final EntityType<? extends Guardian> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        return (random.nextInt(20) == 0 || !level.canSeeSkyFromBelowWater(pos)) && level.getDifficulty() != Difficulty.PEACEFUL && (EntitySpawnReason.isSpawner(spawnReason) || level.getFluidState(pos).is(FluidTags.WATER)) && level.getFluidState(pos.below()).is(FluidTags.WATER);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (!this.isMoving() && !damageSource.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS) && !damageSource.is(DamageTypes.THORNS)) {
            final Entity directEntity = damageSource.getDirectEntity();
            if (directEntity instanceof final LivingEntity livingEntity) {
                livingEntity.hurtServer(level, this.damageSources().thorns(this), 2.0f);
            }
        }
        if (this.randomStrollGoal != null) {
            this.randomStrollGoal.trigger();
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    public int getMaxHeadXRot() {
        return 180;
    }
    
    @Override
    protected void travelInWater(final Vec3 travelVector, final double gravity, final boolean isFalling, final double previousY) {
        this.moveRelative(0.1f, travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
        if (!this.isMoving() && this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
        }
    }
    
    static {
        DATA_ID_MOVING = SynchedEntityData.defineId(Guardian.class, EntityDataSerializers.BOOLEAN);
        DATA_ID_ATTACK_TARGET = SynchedEntityData.defineId(Guardian.class, EntityDataSerializers.INT);
    }
    
    public static class GuardianAttackGoal extends Goal
    {
        private final Guardian guardian;
        public int attackTime;
        private final boolean elder;
        
        public GuardianAttackGoal(final Guardian guardian) {
            this.guardian = guardian;
            this.elder = (guardian instanceof ElderGuardian);
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            final LivingEntity target = this.guardian.getTarget();
            return target != null && target.isAlive();
        }
        
        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() && (this.elder || (this.guardian.getTarget() != null && this.guardian.distanceToSqr(this.guardian.getTarget()) > 9.0));
        }
        
        @Override
        public void start() {
            this.attackTime = -10;
            this.guardian.getNavigation().stop();
            final LivingEntity target = this.guardian.getTarget();
            if (target != null) {
                this.guardian.getLookControl().setLookAt(target, 90.0f, 90.0f);
            }
            this.guardian.needsSync = true;
        }
        
        @Override
        public void stop() {
            this.guardian.setActiveAttackTarget(0);
            this.guardian.setTarget(null);
            this.guardian.randomStrollGoal.trigger();
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            final LivingEntity target = this.guardian.getTarget();
            if (target != null) {
                this.guardian.getNavigation().stop();
                this.guardian.getLookControl().setLookAt(target, 90.0f, 90.0f);
                if (!this.guardian.hasLineOfSight(target)) {
                    this.guardian.setTarget(null);
                }
                else {
                    ++this.attackTime;
                    if (this.attackTime == 0) {
                        this.guardian.setActiveAttackTarget(target.getId());
                        if (!this.guardian.isSilent()) {
                            this.guardian.level().broadcastEntityEvent(this.guardian, (byte)21);
                        }
                    }
                    else if (this.attackTime >= this.guardian.getAttackDuration()) {
                        float f = 1.0f;
                        if (this.guardian.level().getDifficulty() == Difficulty.HARD) {
                            f += 2.0f;
                        }
                        if (this.elder) {
                            f += 2.0f;
                        }
                        final ServerLevel serverLevel = Goal.getServerLevel(this.guardian);
                        target.hurtServer(serverLevel, this.guardian.damageSources().indirectMagic(this.guardian, this.guardian), f);
                        this.guardian.doHurtTarget(serverLevel, target);
                        this.guardian.setTarget(null);
                    }
                    super.tick();
                }
            }
        }
    }
    
    static class GuardianAttackSelector implements TargetingConditions.Selector
    {
        private final Guardian guardian;
        
        public GuardianAttackSelector(final Guardian guardian) {
            this.guardian = guardian;
        }
        
        @Override
        public boolean test(final LivingEntity entity, final ServerLevel level) {
            return (entity instanceof Player || entity instanceof Squid || entity instanceof Axolotl) && entity.distanceToSqr(this.guardian) > 9.0;
        }
    }
    
    static class GuardianMoveControl extends MoveControl
    {
        private final Guardian guardian;
        
        public GuardianMoveControl(final Guardian mob) {
            super(mob);
            this.guardian = mob;
        }
        
        @Override
        public void tick() {
            if (super.operation == Operation.MOVE_TO && !this.guardian.getNavigation().isDone()) {
                final Vec3 vec3 = new Vec3(super.wantedX - this.guardian.getX(), super.wantedY - this.guardian.getY(), super.wantedZ - this.guardian.getZ());
                final double len = vec3.length();
                final double d = vec3.x / len;
                final double d2 = vec3.y / len;
                final double d3 = vec3.z / len;
                final float f = (float)(Mth.atan2(vec3.z, vec3.x) * 180.0 / 3.1415927410125732) - 90.0f;
                this.guardian.setYRot(this.rotlerp(this.guardian.getYRot(), f, 90.0f));
                this.guardian.yBodyRot = this.guardian.getYRot();
                final float f2 = (float)(super.speedModifier * this.guardian.getAttributeValue(Attributes.MOVEMENT_SPEED));
                final float f3 = Mth.lerp(0.125f, this.guardian.getSpeed(), f2);
                this.guardian.setSpeed(f3);
                final double d4 = Math.sin((this.guardian.tickCount + this.guardian.getId()) * 0.5) * 0.05;
                final double cos = Math.cos(this.guardian.getYRot() * 0.017453292f);
                final double sin = Math.sin(this.guardian.getYRot() * 0.017453292f);
                final double d5 = Math.sin((this.guardian.tickCount + this.guardian.getId()) * 0.75) * 0.05;
                this.guardian.setDeltaMovement(this.guardian.getDeltaMovement().add(d4 * cos, d5 * (sin + cos) * 0.25 + f3 * d2 * 0.1, d4 * sin));
                final LookControl lookControl = this.guardian.getLookControl();
                final double d6 = this.guardian.getX() + d * 2.0;
                final double d7 = this.guardian.getEyeY() + d2 / len;
                final double d8 = this.guardian.getZ() + d3 * 2.0;
                double wantedX = lookControl.getWantedX();
                double wantedY = lookControl.getWantedY();
                double wantedZ = lookControl.getWantedZ();
                if (!lookControl.isLookingAtTarget()) {
                    wantedX = d6;
                    wantedY = d7;
                    wantedZ = d8;
                }
                this.guardian.getLookControl().setLookAt(Mth.lerp(0.125, wantedX, d6), Mth.lerp(0.125, wantedY, d7), Mth.lerp(0.125, wantedZ, d8), 10.0f, 40.0f);
                this.guardian.setMoving(true);
            }
            else {
                this.guardian.setSpeed(0.0f);
                this.guardian.setMoving(false);
            }
        }
    }
}
