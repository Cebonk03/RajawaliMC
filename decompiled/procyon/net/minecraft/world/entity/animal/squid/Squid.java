// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.squid;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import java.util.Objects;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.MoverType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.animal.AgeableWaterCreature;

public class Squid extends AgeableWaterCreature
{
    public float xBodyRot;
    public float xBodyRotO;
    public float zBodyRot;
    public float zBodyRotO;
    public float tentacleMovement;
    public float oldTentacleMovement;
    public float tentacleAngle;
    public float oldTentacleAngle;
    private float speed;
    private float tentacleSpeed;
    private float rotateSpeed;
    Vec3 movementVector;
    
    public Squid(final EntityType<? extends Squid> type, final Level level) {
        super(type, level);
        this.movementVector = Vec3.ZERO;
        this.tentacleSpeed = 1.0f / (super.random.nextFloat() + 1.0f) * 0.2f;
    }
    
    @Override
    protected void registerGoals() {
        super.goalSelector.addGoal(0, new SquidRandomMovementGoal(this));
        super.goalSelector.addGoal(1, new SquidFleeGoal());
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0);
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.SQUID_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SQUID_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }
    
    protected SoundEvent getSquirtSound() {
        return SoundEvents.SQUID_SQUIRT;
    }
    
    @Override
    public boolean canBeLeashed() {
        return true;
    }
    
    @Override
    public float getSoundVolume() {
        return 0.4f;
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }
    
    @Override
    public AgeableMob getBreedOffspring(final ServerLevel level, final AgeableMob partner) {
        return EntityType.SQUID.create(level, EntitySpawnReason.BREEDING);
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.08;
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        this.xBodyRotO = this.xBodyRot;
        this.zBodyRotO = this.zBodyRot;
        this.oldTentacleMovement = this.tentacleMovement;
        this.oldTentacleAngle = this.tentacleAngle;
        this.tentacleMovement += this.tentacleSpeed;
        if (this.tentacleMovement > 6.283185307179586) {
            if (this.level().isClientSide()) {
                this.tentacleMovement = 6.2831855f;
            }
            else {
                this.tentacleMovement -= 6.2831855f;
                if (super.random.nextInt(10) == 0) {
                    this.tentacleSpeed = 1.0f / (super.random.nextFloat() + 1.0f) * 0.2f;
                }
                this.level().broadcastEntityEvent(this, (byte)19);
            }
        }
        if (this.isInWater()) {
            if (this.tentacleMovement < 3.1415927f) {
                final float f = this.tentacleMovement / 3.1415927f;
                this.tentacleAngle = Mth.sin(f * f * 3.1415927f) * 3.1415927f * 0.25f;
                if (f > 0.75) {
                    if (this.isLocalInstanceAuthoritative()) {
                        this.setDeltaMovement(this.movementVector);
                    }
                    this.rotateSpeed = 1.0f;
                }
                else {
                    this.rotateSpeed *= 0.8f;
                }
            }
            else {
                this.tentacleAngle = 0.0f;
                if (this.isLocalInstanceAuthoritative()) {
                    this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
                }
                this.rotateSpeed *= 0.99f;
            }
            final Vec3 deltaMovement = this.getDeltaMovement();
            final double d = deltaMovement.horizontalDistance();
            this.setYRot(super.yBodyRot += (-(float)Mth.atan2(deltaMovement.x, deltaMovement.z) * 57.295776f - super.yBodyRot) * 0.1f);
            this.zBodyRot += 3.1415927f * this.rotateSpeed * 1.5f;
            this.xBodyRot += (-(float)Mth.atan2(d, deltaMovement.y) * 57.295776f - this.xBodyRot) * 0.1f;
        }
        else {
            this.tentacleAngle = Mth.abs(Mth.sin(this.tentacleMovement)) * 3.1415927f * 0.25f;
            if (!this.level().isClientSide()) {
                double d2 = this.getDeltaMovement().y;
                if (this.hasEffect(MobEffects.LEVITATION)) {
                    d2 = 0.05 * (this.getEffect(MobEffects.LEVITATION).getAmplifier() + 1);
                }
                else {
                    d2 -= this.getGravity();
                }
                this.setDeltaMovement(0.0, d2 * 0.9800000190734863, 0.0);
            }
            this.xBodyRot += (-90.0f - this.xBodyRot) * 0.02f;
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (super.hurtServer(level, damageSource, amount) && this.getLastHurtByMob() != null) {
            this.spawnInk();
            return true;
        }
        return false;
    }
    
    private Vec3 rotateVector(final Vec3 vector) {
        final Vec3 vec3 = vector.xRot(this.xBodyRotO * 0.017453292f);
        return vec3.yRot(-super.yBodyRotO * 0.017453292f);
    }
    
    private void spawnInk() {
        this.makeSound(this.getSquirtSound());
        final Vec3 vec3 = this.rotateVector(new Vec3(0.0, -1.0, 0.0)).add(this.getX(), this.getY(), this.getZ());
        for (int i = 0; i < 30; ++i) {
            final Vec3 vec4 = this.rotateVector(new Vec3(super.random.nextFloat() * 0.6 - 0.3, -1.0, super.random.nextFloat() * 0.6 - 0.3));
            final float f = this.isBaby() ? 0.1f : 0.3f;
            final Vec3 vec5 = vec4.scale(f + super.random.nextFloat() * 2.0f);
            ((ServerLevel)this.level()).sendParticles(this.getInkParticle(), vec3.x, vec3.y + 0.5, vec3.z, 0, vec5.x, vec5.y, vec5.z, 0.10000000149011612);
        }
    }
    
    protected ParticleOptions getInkParticle() {
        return ParticleTypes.SQUID_INK;
    }
    
    @Override
    public void travel(final Vec3 travelVector) {
        this.move(MoverType.SELF, this.getDeltaMovement());
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 19) {
            this.tentacleMovement = 0.0f;
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public boolean hasMovementVector() {
        return this.movementVector.lengthSqr() > 9.999999747378752E-6;
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, final SpawnGroupData spawnGroupData) {
        final SpawnGroupData spawnGroupData2 = Objects.requireNonNullElseGet(spawnGroupData, () -> new AgeableMobGroupData(0.05f));
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData2);
    }
    
    class SquidFleeGoal extends Goal
    {
        private static final float SQUID_FLEE_SPEED = 3.0f;
        private static final float SQUID_FLEE_MIN_DISTANCE = 5.0f;
        private static final float SQUID_FLEE_MAX_DISTANCE = 10.0f;
        private int fleeTicks;
        
        @Override
        public boolean canUse() {
            final LivingEntity lastHurtByMob = Squid.this.getLastHurtByMob();
            return Squid.this.isInWater() && lastHurtByMob != null && Squid.this.distanceToSqr(lastHurtByMob) < 100.0;
        }
        
        @Override
        public void start() {
            this.fleeTicks = 0;
        }
        
        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }
        
        @Override
        public void tick() {
            ++this.fleeTicks;
            final LivingEntity lastHurtByMob = Squid.this.getLastHurtByMob();
            if (lastHurtByMob != null) {
                Vec3 vec3 = new Vec3(Squid.this.getX() - lastHurtByMob.getX(), Squid.this.getY() - lastHurtByMob.getY(), Squid.this.getZ() - lastHurtByMob.getZ());
                final BlockState blockState = Squid.this.level().getBlockState(BlockPos.containing(Squid.this.getX() + vec3.x, Squid.this.getY() + vec3.y, Squid.this.getZ() + vec3.z));
                final FluidState fluidState = Squid.this.level().getFluidState(BlockPos.containing(Squid.this.getX() + vec3.x, Squid.this.getY() + vec3.y, Squid.this.getZ() + vec3.z));
                if (fluidState.is(FluidTags.WATER) || blockState.isAir()) {
                    final double len = vec3.length();
                    if (len > 0.0) {
                        vec3.normalize();
                        double d = 3.0;
                        if (len > 5.0) {
                            d -= (len - 5.0) / 5.0;
                        }
                        if (d > 0.0) {
                            vec3 = vec3.scale(d);
                        }
                    }
                    if (blockState.isAir()) {
                        vec3 = vec3.subtract(0.0, vec3.y, 0.0);
                    }
                    Squid.this.movementVector = new Vec3(vec3.x / 20.0, vec3.y / 20.0, vec3.z / 20.0);
                }
                if (this.fleeTicks % 10 == 5) {
                    Squid.this.level().addParticle(ParticleTypes.BUBBLE, Squid.this.getX(), Squid.this.getY(), Squid.this.getZ(), 0.0, 0.0, 0.0);
                }
            }
        }
    }
    
    static class SquidRandomMovementGoal extends Goal
    {
        private final Squid squid;
        
        public SquidRandomMovementGoal(final Squid squid) {
            this.squid = squid;
        }
        
        @Override
        public boolean canUse() {
            return true;
        }
        
        @Override
        public void tick() {
            final int noActionTime = this.squid.getNoActionTime();
            if (noActionTime > 100) {
                this.squid.movementVector = Vec3.ZERO;
            }
            else if (this.squid.getRandom().nextInt(Goal.reducedTickDelay(50)) == 0 || !this.squid.wasTouchingWater || !this.squid.hasMovementVector()) {
                final float f = this.squid.getRandom().nextFloat() * 6.2831855f;
                this.squid.movementVector = new Vec3(Mth.cos(f) * 0.2f, -0.1f + this.squid.getRandom().nextFloat() * 0.2f, Mth.sin(f) * 0.2f);
            }
        }
    }
}
