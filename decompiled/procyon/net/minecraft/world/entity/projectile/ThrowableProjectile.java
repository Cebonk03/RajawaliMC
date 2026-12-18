// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile;

import net.minecraft.world.level.block.state.BlockState;
import java.util.Iterator;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public abstract class ThrowableProjectile extends Projectile
{
    private static final float MIN_CAMERA_DISTANCE_SQUARED = 12.25f;
    
    protected ThrowableProjectile(final EntityType<? extends ThrowableProjectile> type, final Level level) {
        super(type, level);
    }
    
    protected ThrowableProjectile(final EntityType<? extends ThrowableProjectile> type, final double x, final double y, final double z, final Level level) {
        this(type, level);
        this.setPos(x, y, z);
    }
    
    @Override
    public boolean shouldRenderAtSqrDistance(final double distance) {
        if (super.tickCount < 2 && distance < 12.25) {
            return false;
        }
        double d = this.getBoundingBox().getSize() * 4.0;
        if (Double.isNaN(d)) {
            d = 4.0;
        }
        d *= 64.0;
        return distance < d * d;
    }
    
    @Override
    public boolean canUsePortal(final boolean allowPassengers) {
        return true;
    }
    
    @Override
    public void tick() {
        this.handleFirstTickBubbleColumn();
        this.applyGravity();
        this.applyInertia();
        final HitResult hitResultOnMoveVector = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        Vec3 location;
        if (hitResultOnMoveVector.getType() != HitResult.Type.MISS) {
            location = hitResultOnMoveVector.getLocation();
        }
        else {
            location = this.position().add(this.getDeltaMovement());
        }
        this.setPos(location);
        this.updateRotation();
        this.applyEffectsFromBlocks();
        super.tick();
        if (hitResultOnMoveVector.getType() != HitResult.Type.MISS && this.isAlive()) {
            this.preHitTargetOrDeflectSelf(hitResultOnMoveVector);
        }
    }
    
    private void applyInertia() {
        final Vec3 deltaMovement = this.getDeltaMovement();
        final Vec3 vec3 = this.position();
        float f2;
        if (this.isInWater()) {
            for (int i = 0; i < 4; ++i) {
                final float f = 0.25f;
                this.level().addParticle(ParticleTypes.BUBBLE, vec3.x - deltaMovement.x * 0.25, vec3.y - deltaMovement.y * 0.25, vec3.z - deltaMovement.z * 0.25, deltaMovement.x, deltaMovement.y, deltaMovement.z);
            }
            f2 = 0.8f;
        }
        else {
            f2 = 0.99f;
        }
        this.setDeltaMovement(deltaMovement.scale(f2));
    }
    
    private void handleFirstTickBubbleColumn() {
        if (super.firstTick) {
            for (final BlockPos blockPos : BlockPos.betweenClosed(this.getBoundingBox())) {
                final BlockState blockState = this.level().getBlockState(blockPos);
                if (blockState.is(Blocks.BUBBLE_COLUMN)) {
                    blockState.entityInside(this.level(), blockPos, this, InsideBlockEffectApplier.NOOP, true);
                }
            }
        }
    }
    
    @Override
    protected double getDefaultGravity() {
        return 0.03;
    }
}
