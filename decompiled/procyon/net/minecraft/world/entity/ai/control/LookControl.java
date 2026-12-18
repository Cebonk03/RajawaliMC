// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.control;

import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Mob;

public class LookControl implements Control
{
    protected final Mob mob;
    protected float yMaxRotSpeed;
    protected float xMaxRotAngle;
    protected int lookAtCooldown;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;
    
    public LookControl(final Mob mob) {
        this.mob = mob;
    }
    
    public void setLookAt(final Vec3 lookVector) {
        this.setLookAt(lookVector.x, lookVector.y, lookVector.z);
    }
    
    public void setLookAt(final Entity entity) {
        this.setLookAt(entity.getX(), entity.getEyeY(), entity.getZ());
    }
    
    public void setLookAt(final Entity entity, final float deltaYaw, final float deltaPitch) {
        this.setLookAt(entity.getX(), entity.getEyeY(), entity.getZ(), deltaYaw, deltaPitch);
    }
    
    public void setLookAt(final double x, final double y, final double z) {
        this.setLookAt(x, y, z, (float)this.mob.getHeadRotSpeed(), (float)this.mob.getMaxHeadXRot());
    }
    
    public void setLookAt(final double x, final double y, final double z, final float deltaYaw, final float deltaPitch) {
        this.wantedX = x;
        this.wantedY = y;
        this.wantedZ = z;
        this.yMaxRotSpeed = deltaYaw;
        this.xMaxRotAngle = deltaPitch;
        this.lookAtCooldown = 2;
    }
    
    public void tick() {
        if (this.resetXRotOnTick()) {
            this.mob.setXRot(0.0f);
        }
        if (this.lookAtCooldown > 0) {
            --this.lookAtCooldown;
            this.getYRotD().ifPresent(rotationWanted -> this.mob.yHeadRot = this.rotateTowards(this.mob.yHeadRot, rotationWanted, this.yMaxRotSpeed));
            this.getXRotD().ifPresent(_float -> this.mob.setXRot(this.rotateTowards(this.mob.getXRot(), _float, this.xMaxRotAngle)));
        }
        else {
            this.mob.yHeadRot = this.rotateTowards(this.mob.yHeadRot, this.mob.yBodyRot, 10.0f);
        }
        this.clampHeadRotationToBody();
    }
    
    protected void clampHeadRotationToBody() {
        if (!this.mob.getNavigation().isDone()) {
            this.mob.yHeadRot = Mth.rotateIfNecessary(this.mob.yHeadRot, this.mob.yBodyRot, (float)this.mob.getMaxHeadYRot());
        }
    }
    
    protected boolean resetXRotOnTick() {
        return true;
    }
    
    public boolean isLookingAtTarget() {
        return this.lookAtCooldown > 0;
    }
    
    public double getWantedX() {
        return this.wantedX;
    }
    
    public double getWantedY() {
        return this.wantedY;
    }
    
    public double getWantedZ() {
        return this.wantedZ;
    }
    
    protected Optional<Float> getXRotD() {
        final double d = this.wantedX - this.mob.getX();
        final double d2 = this.wantedY - this.mob.getEyeY();
        final double d3 = this.wantedZ - this.mob.getZ();
        final double squareRoot = Math.sqrt(d * d + d3 * d3);
        return (Math.abs(d2) <= 9.999999747378752E-6 && Math.abs(squareRoot) <= 9.999999747378752E-6) ? Optional.empty() : Optional.of((float)(-(Mth.atan2(d2, squareRoot) * 180.0 / 3.1415927410125732)));
    }
    
    protected Optional<Float> getYRotD() {
        final double d = this.wantedX - this.mob.getX();
        final double d2 = this.wantedZ - this.mob.getZ();
        return (Math.abs(d2) <= 9.999999747378752E-6 && Math.abs(d) <= 9.999999747378752E-6) ? Optional.empty() : Optional.of((float)(Mth.atan2(d2, d) * 180.0 / 3.1415927410125732) - 90.0f);
    }
}
