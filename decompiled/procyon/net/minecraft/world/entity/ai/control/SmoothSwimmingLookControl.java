// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class SmoothSwimmingLookControl extends LookControl
{
    private final int maxYRotFromCenter;
    private static final int HEAD_TILT_X = 10;
    private static final int HEAD_TILT_Y = 20;
    
    public SmoothSwimmingLookControl(final Mob mob, final int maxYRotFromCenter) {
        super(mob);
        this.maxYRotFromCenter = maxYRotFromCenter;
    }
    
    @Override
    public void tick() {
        if (super.lookAtCooldown > 0) {
            --super.lookAtCooldown;
            this.getYRotD().ifPresent(rotationWanted -> super.mob.yHeadRot = this.rotateTowards(super.mob.yHeadRot, rotationWanted + 20.0f, super.yMaxRotSpeed));
            this.getXRotD().ifPresent(_float -> super.mob.setXRot(this.rotateTowards(super.mob.getXRot(), _float + 10.0f, super.xMaxRotAngle)));
        }
        else {
            if (super.mob.getNavigation().isDone()) {
                super.mob.setXRot(this.rotateTowards(super.mob.getXRot(), 0.0f, 5.0f));
            }
            super.mob.yHeadRot = this.rotateTowards(super.mob.yHeadRot, super.mob.yBodyRot, super.yMaxRotSpeed);
        }
        final float f = Mth.wrapDegrees(super.mob.yHeadRot - super.mob.yBodyRot);
        if (f < -this.maxYRotFromCenter) {
            final Mob mob = super.mob;
            mob.yBodyRot -= 4.0f;
        }
        else if (f > this.maxYRotFromCenter) {
            final Mob mob2 = super.mob;
            mob2.yBodyRot += 4.0f;
        }
    }
}
