// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.entity.Entity;
import java.util.EnumSet;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.network.syncher.EntityDataAccessor;

public class Blaze extends Monster
{
    private float allowedHeightOffset;
    private int nextHeightOffsetChangeTick;
    public static final EntityDataAccessor<Byte> DATA_FLAGS_ID;
    
    public Blaze(final EntityType<? extends Blaze> type, final Level level) {
        super(type, level);
        this.allowedHeightOffset = 0.5f;
        this.setPathfindingMalus(PathType.WATER, -1.0f);
        this.setPathfindingMalus(PathType.LAVA, 8.0f);
        this.setPathfindingMalus(PathType.DANGER_FIRE, 0.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, 0.0f);
        super.xpReward = 10;
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(4, new BlazeAttackGoal(this));
        super.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 1.0));
        super.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.0f));
        super.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0f));
        super.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[0]).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.MOVEMENT_SPEED, 0.23000000417232513).add(Attributes.FOLLOW_RANGE, 48.0);
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(Blaze.DATA_FLAGS_ID, (Byte)0);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.BLAZE_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.BLAZE_DEATH;
    }
    
    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }
    
    @Override
    public void aiStep() {
        if (!this.onGround() && this.getDeltaMovement().y < 0.0) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
        }
        if (this.level().isClientSide()) {
            if (super.random.nextInt(24) == 0 && !this.isSilent()) {
                this.level().playLocalSound(this.getX() + 0.5, this.getY() + 0.5, this.getZ() + 0.5, SoundEvents.BLAZE_BURN, this.getSoundSource(), 1.0f + super.random.nextFloat(), super.random.nextFloat() * 0.7f + 0.3f, false);
            }
            for (int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.5), this.getRandomY(), this.getRandomZ(0.5), 0.0, 0.0, 0.0);
            }
        }
        super.aiStep();
    }
    
    @Override
    public boolean isSensitiveToWater() {
        return true;
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        --this.nextHeightOffsetChangeTick;
        if (this.nextHeightOffsetChangeTick <= 0) {
            this.nextHeightOffsetChangeTick = 100;
            this.allowedHeightOffset = (float)super.random.triangle(0.5, 6.891);
        }
        final LivingEntity target = this.getTarget();
        if (target != null && target.getEyeY() > this.getEyeY() + this.allowedHeightOffset && this.canAttack(target)) {
            final Vec3 deltaMovement = this.getDeltaMovement();
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, (0.30000001192092896 - deltaMovement.y) * 0.30000001192092896, 0.0));
            super.needsSync = true;
        }
        super.customServerAiStep(level);
    }
    
    @Override
    public boolean isOnFire() {
        return this.isCharged();
    }
    
    private boolean isCharged() {
        return (super.entityData.get(Blaze.DATA_FLAGS_ID) & 0x1) != 0x0;
    }
    
    void setCharged(final boolean charged) {
        byte b = super.entityData.get(Blaze.DATA_FLAGS_ID);
        if (charged) {
            b |= 0x1;
        }
        else {
            b &= 0xFFFFFFFE;
        }
        super.entityData.set(Blaze.DATA_FLAGS_ID, b);
    }
    
    static {
        DATA_FLAGS_ID = SynchedEntityData.defineId(Blaze.class, EntityDataSerializers.BYTE);
    }
    
    static class BlazeAttackGoal extends Goal
    {
        private final Blaze blaze;
        private int attackStep;
        private int attackTime;
        private int lastSeen;
        
        public BlazeAttackGoal(final Blaze blaze) {
            this.blaze = blaze;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }
        
        @Override
        public boolean canUse() {
            final LivingEntity target = this.blaze.getTarget();
            return target != null && target.isAlive() && this.blaze.canAttack(target);
        }
        
        @Override
        public void start() {
            this.attackStep = 0;
        }
        
        @Override
        public void stop() {
            this.blaze.setCharged(false);
            this.lastSeen = 0;
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            --this.attackTime;
            final LivingEntity target = this.blaze.getTarget();
            if (target != null) {
                final boolean hasLineOfSight = this.blaze.getSensing().hasLineOfSight(target);
                if (hasLineOfSight) {
                    this.lastSeen = 0;
                }
                else {
                    ++this.lastSeen;
                }
                final double d = this.blaze.distanceToSqr(target);
                if (d < 4.0) {
                    if (!hasLineOfSight) {
                        return;
                    }
                    if (this.attackTime <= 0) {
                        this.attackTime = 20;
                        this.blaze.doHurtTarget(Goal.getServerLevel(this.blaze), target);
                    }
                    this.blaze.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
                }
                else if (d < this.getFollowDistance() * this.getFollowDistance() && hasLineOfSight) {
                    final double d2 = target.getX() - this.blaze.getX();
                    final double d3 = target.getY(0.5) - this.blaze.getY(0.5);
                    final double d4 = target.getZ() - this.blaze.getZ();
                    if (this.attackTime <= 0) {
                        ++this.attackStep;
                        if (this.attackStep == 1) {
                            this.attackTime = 60;
                            this.blaze.setCharged(true);
                        }
                        else if (this.attackStep <= 4) {
                            this.attackTime = 6;
                        }
                        else {
                            this.attackTime = 100;
                            this.attackStep = 0;
                            this.blaze.setCharged(false);
                        }
                        if (this.attackStep > 1) {
                            final double d5 = Math.sqrt(Math.sqrt(d)) * 0.5;
                            if (!this.blaze.isSilent()) {
                                this.blaze.level().levelEvent(null, 1018, this.blaze.blockPosition(), 0);
                            }
                            for (int i = 0; i < 1; ++i) {
                                final Vec3 vec3 = new Vec3(this.blaze.getRandom().triangle(d2, 2.297 * d5), d3, this.blaze.getRandom().triangle(d4, 2.297 * d5));
                                final SmallFireball smallFireball = new SmallFireball(this.blaze.level(), this.blaze, vec3.normalize());
                                smallFireball.setPos(smallFireball.getX(), this.blaze.getY(0.5) + 0.5, smallFireball.getZ());
                                this.blaze.level().addFreshEntity(smallFireball);
                            }
                        }
                    }
                    this.blaze.getLookControl().setLookAt(target, 10.0f, 10.0f);
                }
                else if (this.lastSeen < 5) {
                    this.blaze.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
                }
                super.tick();
            }
        }
        
        private double getFollowDistance() {
            return this.blaze.getAttributeValue(Attributes.FOLLOW_RANGE);
        }
    }
}
