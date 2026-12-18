// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.control;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class SmoothSwimmingMoveControl extends MoveControl
{
    private static final float FULL_SPEED_TURN_THRESHOLD = 10.0f;
    private static final float STOP_TURN_THRESHOLD = 60.0f;
    private final int maxTurnX;
    private final int maxTurnY;
    private final float inWaterSpeedModifier;
    private final float outsideWaterSpeedModifier;
    private final boolean applyGravity;
    
    public SmoothSwimmingMoveControl(final Mob mob, final int maxTurnX, final int maxTurnY, final float inWaterSpeedModifier, final float outsideWaterSpeedModifier, final boolean applyGravity) {
        super(mob);
        this.maxTurnX = maxTurnX;
        this.maxTurnY = maxTurnY;
        this.inWaterSpeedModifier = inWaterSpeedModifier;
        this.outsideWaterSpeedModifier = outsideWaterSpeedModifier;
        this.applyGravity = applyGravity;
    }
    
    @Override
    public void tick() {
        if (this.applyGravity && super.mob.isInWater()) {
            super.mob.setDeltaMovement(super.mob.getDeltaMovement().add(0.0, 0.005, 0.0));
        }
        if (super.operation == Operation.MOVE_TO && !super.mob.getNavigation().isDone()) {
            final double d = super.wantedX - super.mob.getX();
            final double d2 = super.wantedY - super.mob.getY();
            final double d3 = super.wantedZ - super.mob.getZ();
            final double d4 = d * d + d2 * d2 + d3 * d3;
            if (d4 < 2.500000277905201E-7) {
                super.mob.setZza(0.0f);
            }
            else {
                final float f = (float)(Mth.atan2(d3, d) * 180.0 / 3.1415927410125732) - 90.0f;
                super.mob.setYRot(this.rotlerp(super.mob.getYRot(), f, (float)this.maxTurnY));
                super.mob.yBodyRot = super.mob.getYRot();
                super.mob.yHeadRot = super.mob.getYRot();
                final float f2 = (float)(super.speedModifier * super.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
                if (super.mob.isInWater()) {
                    super.mob.setSpeed(f2 * this.inWaterSpeedModifier);
                    final double squareRoot = Math.sqrt(d * d + d3 * d3);
                    if (Math.abs(d2) > 9.999999747378752E-6 || Math.abs(squareRoot) > 9.999999747378752E-6) {
                        float f3 = -(float)(Mth.atan2(d2, squareRoot) * 180.0 / 3.1415927410125732);
                        f3 = Mth.clamp(Mth.wrapDegrees(f3), (float)(-this.maxTurnX), (float)this.maxTurnX);
                        super.mob.setXRot(this.rotateTowards(super.mob.getXRot(), f3, 5.0f));
                    }
                    float f3 = Mth.cos(super.mob.getXRot() * 0.017453292f);
                    final float sin = Mth.sin(super.mob.getXRot() * 0.017453292f);
                    super.mob.zza = f3 * f2;
                    super.mob.yya = -sin * f2;
                }
                else {
                    final float abs = Math.abs(Mth.wrapDegrees(super.mob.getYRot() - f));
                    final float turningSpeedFactor = getTurningSpeedFactor(abs);
                    super.mob.setSpeed(f2 * this.outsideWaterSpeedModifier * turningSpeedFactor);
                }
            }
        }
        else {
            super.mob.setSpeed(0.0f);
            super.mob.setXxa(0.0f);
            super.mob.setYya(0.0f);
            super.mob.setZza(0.0f);
        }
    }
    
    private static float getTurningSpeedFactor(final float degreesToTurn) {
        return 1.0f - Mth.clamp((degreesToTurn - 10.0f) / 50.0f, 0.0f, 1.0f);
    }
}
