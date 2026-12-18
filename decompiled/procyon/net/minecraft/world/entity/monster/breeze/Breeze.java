// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.breeze;

import net.minecraft.util.RandomSource;
import net.minecraft.util.debug.DebugBreezeInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueSource;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Collection;
import net.minecraft.world.entity.ai.Brain;
import com.mojang.serialization.Dynamic;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.monster.Monster;

public class Breeze extends Monster
{
    private static final int SLIDE_PARTICLES_AMOUNT = 20;
    private static final int IDLE_PARTICLES_AMOUNT = 1;
    private static final int JUMP_DUST_PARTICLES_AMOUNT = 20;
    private static final int JUMP_TRAIL_PARTICLES_AMOUNT = 3;
    private static final int JUMP_TRAIL_DURATION_TICKS = 5;
    private static final int JUMP_CIRCLE_DISTANCE_Y = 10;
    private static final float FALL_DISTANCE_SOUND_TRIGGER_THRESHOLD = 3.0f;
    private static final int WHIRL_SOUND_FREQUENCY_MIN = 1;
    private static final int WHIRL_SOUND_FREQUENCY_MAX = 80;
    public AnimationState idle;
    public AnimationState slide;
    public AnimationState slideBack;
    public AnimationState longJump;
    public AnimationState shoot;
    public AnimationState inhale;
    private int jumpTrailStartedTick;
    private int soundTick;
    private static final ProjectileDeflection PROJECTILE_DEFLECTION;
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.6299999952316284).add(Attributes.MAX_HEALTH, 30.0).add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.ATTACK_DAMAGE, 3.0);
    }
    
    public Breeze(final EntityType<? extends Monster> type, final Level level) {
        super(type, level);
        this.idle = new AnimationState();
        this.slide = new AnimationState();
        this.slideBack = new AnimationState();
        this.longJump = new AnimationState();
        this.shoot = new AnimationState();
        this.inhale = new AnimationState();
        this.jumpTrailStartedTick = 0;
        this.soundTick = 0;
        this.setPathfindingMalus(PathType.DANGER_TRAPDOOR, -1.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0f);
        super.xpReward = 10;
    }
    
    @Override
    protected Brain<?> makeBrain(final Dynamic<?> dynamic) {
        return BreezeAi.makeBrain(this, this.brainProvider().makeBrain(dynamic));
    }
    
    @Override
    public Brain<Breeze> getBrain() {
        return (Brain<Breeze>)super.getBrain();
    }
    
    @Override
    protected Brain.Provider<Breeze> brainProvider() {
        return Brain.provider((Collection<? extends MemoryModuleType<?>>)BreezeAi.MEMORY_TYPES, (Collection<? extends SensorType<? extends Sensor<? super Breeze>>>)BreezeAi.SENSOR_TYPES);
    }
    
    @Override
    public void onSyncedDataUpdated(final EntityDataAccessor<?> key) {
        if (this.level().isClientSide() && Entity.DATA_POSE.equals(key)) {
            this.resetAnimations();
            final Pose pose = this.getPose();
            switch (pose) {
                case SHOOTING: {
                    this.shoot.startIfStopped(super.tickCount);
                    break;
                }
                case INHALING: {
                    this.inhale.startIfStopped(super.tickCount);
                    break;
                }
                case SLIDING: {
                    this.slide.startIfStopped(super.tickCount);
                    break;
                }
            }
        }
        super.onSyncedDataUpdated(key);
    }
    
    private void resetAnimations() {
        this.shoot.stop();
        this.idle.stop();
        this.inhale.stop();
        this.longJump.stop();
    }
    
    @Override
    public void tick() {
        final Pose pose = this.getPose();
        switch (pose) {
            case SHOOTING:
            case INHALING:
            case STANDING: {
                this.resetJumpTrail().emitGroundParticles(1 + this.getRandom().nextInt(1));
                break;
            }
            case SLIDING: {
                this.emitGroundParticles(20);
                break;
            }
            case LONG_JUMPING: {
                this.longJump.startIfStopped(super.tickCount);
                this.emitJumpTrailParticles();
                break;
            }
        }
        this.idle.startIfStopped(super.tickCount);
        if (pose != Pose.SLIDING && this.slide.isStarted()) {
            this.slideBack.start(super.tickCount);
            this.slide.stop();
        }
        this.soundTick = ((this.soundTick == 0) ? super.random.nextIntBetweenInclusive(1, 80) : (this.soundTick - 1));
        if (this.soundTick == 0) {
            this.playWhirlSound();
        }
        super.tick();
    }
    
    public Breeze resetJumpTrail() {
        this.jumpTrailStartedTick = 0;
        return this;
    }
    
    public void emitJumpTrailParticles() {
        if (++this.jumpTrailStartedTick <= 5) {
            final BlockState blockState = this.getInBlockState().isAir() ? this.getBlockStateOn() : this.getInBlockState();
            final Vec3 deltaMovement = this.getDeltaMovement();
            final Vec3 vec3 = this.position().add(deltaMovement).add(0.0, 0.10000000149011612, 0.0);
            for (int i = 0; i < 3; ++i) {
                this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), vec3.x, vec3.y, vec3.z, 0.0, 0.0, 0.0);
            }
        }
    }
    
    public void emitGroundParticles(final int count) {
        if (!this.isPassenger()) {
            final Vec3 center = this.getBoundingBox().getCenter();
            final Vec3 vec3 = new Vec3(center.x, this.position().y, center.z);
            final BlockState blockState = this.getInBlockState().isAir() ? this.getBlockStateOn() : this.getInBlockState();
            if (blockState.getRenderShape() != RenderShape.INVISIBLE) {
                for (int i = 0; i < count; ++i) {
                    this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), vec3.x, vec3.y, vec3.z, 0.0, 0.0, 0.0);
                }
            }
        }
    }
    
    @Override
    public void playAmbientSound() {
        if (this.getTarget() == null || !this.onGround()) {
            this.level().playLocalSound(this, this.getAmbientSound(), this.getSoundSource(), 1.0f, 1.0f);
        }
    }
    
    public void playWhirlSound() {
        final float f = 0.7f + 0.4f * super.random.nextFloat();
        final float f2 = 0.8f + 0.2f * super.random.nextFloat();
        this.level().playLocalSound(this, SoundEvents.BREEZE_WHIRL, this.getSoundSource(), f2, f);
    }
    
    @Override
    public ProjectileDeflection deflection(final Projectile projectile) {
        if (projectile.getType() != EntityType.BREEZE_WIND_CHARGE && projectile.getType() != EntityType.WIND_CHARGE) {
            return this.getType().is(EntityTypeTags.DEFLECTS_PROJECTILES) ? Breeze.PROJECTILE_DEFLECTION : ProjectileDeflection.NONE;
        }
        return ProjectileDeflection.NONE;
    }
    
    @Override
    public SoundSource getSoundSource() {
        return SoundSource.HOSTILE;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.BREEZE_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.BREEZE_HURT;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return this.onGround() ? SoundEvents.BREEZE_IDLE_GROUND : SoundEvents.BREEZE_IDLE_AIR;
    }
    
    public Optional<LivingEntity> getHurtBy() {
        return this.getBrain().getMemory(MemoryModuleType.HURT_BY).map((Function<? super DamageSource, ?>)DamageSource::getEntity).filter(entity -> entity instanceof LivingEntity).map(entity -> entity);
    }
    
    public boolean withinInnerCircleRange(final Vec3 pos) {
        final Vec3 center = this.blockPosition().getCenter();
        return pos.closerThan(center, 4.0, 10.0);
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        this.getBrain().tick(level, this);
        BreezeAi.updateActivity(this);
        super.customServerAiStep(level);
    }
    
    @Override
    public boolean canAttackType(final EntityType<?> type) {
        if (this.getTarget() != null) {
            return this.getTarget().getType() == type;
        }
        return type == EntityType.PLAYER || type == EntityType.IRON_GOLEM;
    }
    
    @Override
    public int getMaxHeadYRot() {
        return 30;
    }
    
    @Override
    public int getHeadRotSpeed() {
        return 25;
    }
    
    public double getFiringYPosition() {
        return this.getY() + this.getBbHeight() / 2.0f + 0.30000001192092896;
    }
    
    @Override
    public boolean isInvulnerableTo(final ServerLevel level, final DamageSource damageSource) {
        return damageSource.getEntity() instanceof Breeze || super.isInvulnerableTo(level, damageSource);
    }
    
    @Override
    public double getFluidJumpThreshold() {
        return this.getEyeHeight();
    }
    
    @Override
    public boolean causeFallDamage(final double fallDistance, final float damageMultiplier, final DamageSource damageSource) {
        if (fallDistance > 3.0) {
            this.playSound(SoundEvents.BREEZE_LAND, 1.0f, 1.0f);
        }
        return super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }
    
    @Override
    public LivingEntity getTarget() {
        return this.getTargetFromBrain();
    }
    
    @Override
    public void registerDebugValues(final ServerLevel level, final DebugValueSource.Registration registrar) {
        super.registerDebugValues(level, registrar);
        registrar.register(DebugSubscriptions.BREEZES, () -> new DebugBreezeInfo(this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).map((Function<? super LivingEntity, ? extends Integer>)Entity::getId), this.getBrain().getMemory(MemoryModuleType.BREEZE_JUMP_TARGET)));
    }
    
    static {
        PROJECTILE_DEFLECTION = ((projectile, entity, random) -> {
            entity.level().playSound(null, entity, SoundEvents.BREEZE_DEFLECT, entity.getSoundSource(), 1.0f, 1.0f);
            ProjectileDeflection.REVERSE.deflect(projectile, entity, random);
        });
    }
}
