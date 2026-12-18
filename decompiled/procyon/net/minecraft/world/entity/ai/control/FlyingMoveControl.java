// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.control;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class FlyingMoveControl extends MoveControl
{
    private final int maxTurn;
    private final boolean hoversInPlace;
    
    public FlyingMoveControl(final Mob mob, final int maxTurn, final boolean hoversInPlace) {
        super(mob);
        this.maxTurn = maxTurn;
        this.hoversInPlace = hoversInPlace;
    }
    
    @Override
    public void tick() {
        if (super.operation == Operation.MOVE_TO) {
            super.operation = Operation.WAIT;
            super.mob.setNoGravity(true);
            final double d = super.wantedX - super.mob.getX();
            final double d2 = super.wantedY - super.mob.getY();
            final double d3 = super.wantedZ - super.mob.getZ();
            final double d4 = d * d + d2 * d2 + d3 * d3;
            if (d4 < 2.500000277905201E-7) {
                super.mob.setYya(0.0f);
                super.mob.setZza(0.0f);
                return;
            }
            final float f = (float)(Mth.atan2(d3, d) * 180.0 / 3.1415927410125732) - 90.0f;
            super.mob.setYRot(this.rotlerp(super.mob.getYRot(), f, 90.0f));
            float f2;
            if (super.mob.onGround()) {
                f2 = (float)(super.speedModifier * super.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            }
            else {
                f2 = (float)(super.speedModifier * super.mob.getAttributeValue(Attributes.FLYING_SPEED));
            }
            super.mob.setSpeed(f2);
            final double squareRoot = Math.sqrt(d * d + d3 * d3);
            if (Math.abs(d2) > 9.999999747378752E-6 || Math.abs(squareRoot) > 9.999999747378752E-6) {
                final float f3 = (float)(-(Mth.atan2(d2, squareRoot) * 180.0 / 3.1415927410125732));
                super.mob.setXRot(this.rotlerp(super.mob.getXRot(), f3, (float)this.maxTurn));
                super.mob.setYya((d2 > 0.0) ? f2 : (-f2));
            }
        }
        else {
            if (!this.hoversInPlace) {
                super.mob.setNoGravity(false);
            }
            super.mob.setYya(0.0f);
            super.mob.setZza(0.0f);
        }
    }
}
