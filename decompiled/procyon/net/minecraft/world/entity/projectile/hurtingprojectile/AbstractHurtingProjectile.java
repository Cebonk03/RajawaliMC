// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.hurtingprojectile;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;

public abstract class AbstractHurtingProjectile extends Projectile
{
    public static final double INITAL_ACCELERATION_POWER = 0.1;
    public static final double DEFLECTION_SCALE = 0.5;
    public double accelerationPower;
    public float bukkitYield;
    public boolean isIncendiary;
    
    protected AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final Level level) {
        super(type, level);
        this.accelerationPower = 0.1;
        this.bukkitYield = 1.0f;
        this.isIncendiary = true;
    }
    
    protected AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final double x, final double y, final double z, final Level level) {
        this(type, level);
        this.setPos(x, y, z);
    }
    
    public AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final double x, final double y, final double z, final Vec3 movement, final Level level) {
        this(type, level);
        this.snapTo(x, y, z, this.getYRot(), this.getXRot());
        this.reapplyPosition();
        this.assignDirectionalMovement(movement, this.accelerationPower);
    }
    
    public AbstractHurtingProjectile(final EntityType<? extends AbstractHurtingProjectile> type, final LivingEntity owner, final Vec3 movement, final Level level) {
        this(type, owner.getX(), owner.getY(), owner.getZ(), movement, level);
        this.setOwner(owner);
        this.setRot(owner.getYRot(), owner.getXRot());
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        double d = this.getBoundingBox().getSize() * 4.0;
        if (Double.isNaN(d)) {
            d = 4.0;
        }
        d *= 64.0;
        return distance < d * d;
    }
    
    protected ClipContext.Block getClipType() {
        return ClipContext.Block.COLLIDER;
    }
    
    @Override
    public void tick() {
        final Entity owner = this.getOwner();
        this.applyInertia();
        if (this.level().isClientSide() || ((owner == null || !owner.isRemoved()) && this.level().hasChunkAt(this.blockPosition()))) {
            final HitResult hitResultOnMoveVector = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity, this.getClipType());
            Vec3 location;
            if (hitResultOnMoveVector.getType() != HitResult.Type.MISS) {
                location = hitResultOnMoveVector.getLocation();
            }
            else {
                location = this.position().add(this.getDeltaMovement());
            }
            ProjectileUtil.rotateTowardsMovement(this, 0.2f);
            this.setPos(location);
            this.applyEffectsFromBlocks();
            super.tick();
            if (this.shouldBurn()) {
                this.igniteForSeconds(1.0f);
            }
            if (hitResultOnMoveVector.getType() != HitResult.Type.MISS && this.isAlive()) {
                this.preHitTargetOrDeflectSelf(hitResultOnMoveVector);
            }
            this.createParticleTrail();
        }
        else {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
        }
    }
    
    private void applyInertia() {
        final Vec3 deltaMovement = this.getDeltaMovement();
        final Vec3 vec3 = this.position();
        float liquidInertia;
        if (this.isInWater()) {
            for (int i = 0; i < 4; ++i) {
                final float f = 0.25f;
                this.level().addParticle(ParticleTypes.BUBBLE, vec3.x - deltaMovement.x * 0.25, vec3.y - deltaMovement.y * 0.25, vec3.z - deltaMovement.z * 0.25, deltaMovement.x, deltaMovement.y, deltaMovement.z);
            }
            liquidInertia = this.getLiquidInertia();
        }
        else {
            liquidInertia = this.getInertia();
        }
        this.setDeltaMovement(deltaMovement.add(deltaMovement.normalize().scale(this.accelerationPower)).scale(liquidInertia));
    }
    
    private void createParticleTrail() {
        final ParticleOptions trailParticle = this.getTrailParticle();
        final Vec3 vec3 = this.position();
        if (trailParticle != null) {
            this.level().addParticle(trailParticle, vec3.x, vec3.y + 0.5, vec3.z, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        return false;
    }
    
    @Override
    protected boolean canHitEntity(final Entity target) {
        return super.canHitEntity(target) && !target.noPhysics;
    }
    
    protected boolean shouldBurn() {
        return true;
    }
    
    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SMOKE;
    }
    
    protected float getInertia() {
        return 0.95f;
    }
    
    protected float getLiquidInertia() {
        return 0.8f;
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putDouble("acceleration_power", this.accelerationPower);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.accelerationPower = input.getDoubleOr("acceleration_power", 0.1);
    }
    
    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0f;
    }
    
    public void assignDirectionalMovement(final Vec3 movement, final double accelerationPower) {
        this.setDeltaMovement(movement.normalize().scale(accelerationPower));
        super.needsSync = true;
    }
    
    @Override
    protected void onDeflection(final boolean deflectedByPlayer) {
        super.onDeflection(deflectedByPlayer);
        if (deflectedByPlayer) {
            this.accelerationPower = 0.1;
        }
        else {
            this.accelerationPower *= 0.5;
        }
    }
}
