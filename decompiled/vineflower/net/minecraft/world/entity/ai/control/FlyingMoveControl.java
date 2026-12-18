package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class FlyingMoveControl extends MoveControl {
   private final int maxTurn;
   private final boolean hoversInPlace;

   public FlyingMoveControl(Mob mob, int maxTurn, boolean hoversInPlace) {
      super(mob);
      this.maxTurn = maxTurn;
      this.hoversInPlace = hoversInPlace;
   }

   @Override
   public void tick() {
      if (super.operation == MoveControl.Operation.MOVE_TO) {
         super.operation = MoveControl.Operation.WAIT;
         super.mob.setNoGravity(true);
         double d = super.wantedX - super.mob.getX();
         double d1 = super.wantedY - super.mob.getY();
         double d2 = super.wantedZ - super.mob.getZ();
         double d3 = d * d + d1 * d1 + d2 * d2;
         if (d3 < 2.5000003E-7F) {
            super.mob.setYya(0.0F);
            super.mob.setZza(0.0F);
            return;
         }

         float f = (float)(Mth.atan2(d2, d) * 180.0 / (float) Math.PI) - 90.0F;
         super.mob.setYRot(this.rotlerp(super.mob.getYRot(), f, 90.0F));
         float f1;
         if (super.mob.onGround()) {
            f1 = (float)(super.speedModifier * super.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
         } else {
            f1 = (float)(super.speedModifier * super.mob.getAttributeValue(Attributes.FLYING_SPEED));
         }

         super.mob.setSpeed(f1);
         double squareRoot = Math.sqrt(d * d + d2 * d2);
         if (Math.abs(d1) > 1.0E-5F || Math.abs(squareRoot) > 1.0E-5F) {
            float f2 = (float)(-(Mth.atan2(d1, squareRoot) * 180.0 / (float) Math.PI));
            super.mob.setXRot(this.rotlerp(super.mob.getXRot(), f2, this.maxTurn));
            super.mob.setYya(d1 > 0.0 ? f1 : -f1);
         }
      } else {
         if (!this.hoversInPlace) {
            super.mob.setNoGravity(false);
         }

         super.mob.setYya(0.0F);
         super.mob.setZza(0.0F);
      }
   }
}
