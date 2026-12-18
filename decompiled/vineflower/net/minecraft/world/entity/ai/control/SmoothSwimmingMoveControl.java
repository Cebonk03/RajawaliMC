package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class SmoothSwimmingMoveControl extends MoveControl {
   private static final float FULL_SPEED_TURN_THRESHOLD = 10.0F;
   private static final float STOP_TURN_THRESHOLD = 60.0F;
   private final int maxTurnX;
   private final int maxTurnY;
   private final float inWaterSpeedModifier;
   private final float outsideWaterSpeedModifier;
   private final boolean applyGravity;

   public SmoothSwimmingMoveControl(Mob mob, int maxTurnX, int maxTurnY, float inWaterSpeedModifier, float outsideWaterSpeedModifier, boolean applyGravity) {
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

      if (super.operation == MoveControl.Operation.MOVE_TO && !super.mob.getNavigation().isDone()) {
         double d = super.wantedX - super.mob.getX();
         double d1 = super.wantedY - super.mob.getY();
         double d2 = super.wantedZ - super.mob.getZ();
         double d3 = d * d + d1 * d1 + d2 * d2;
         if (d3 < 2.5000003E-7F) {
            super.mob.setZza(0.0F);
         } else {
            float f = (float)(Mth.atan2(d2, d) * 180.0 / (float) Math.PI) - 90.0F;
            super.mob.setYRot(this.rotlerp(super.mob.getYRot(), f, this.maxTurnY));
            super.mob.yBodyRot = super.mob.getYRot();
            super.mob.yHeadRot = super.mob.getYRot();
            float f1 = (float)(super.speedModifier * super.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            if (super.mob.isInWater()) {
               super.mob.setSpeed(f1 * this.inWaterSpeedModifier);
               double squareRoot = Math.sqrt(d * d + d2 * d2);
               if (Math.abs(d1) > 1.0E-5F || Math.abs(squareRoot) > 1.0E-5F) {
                  float f2 = -((float)(Mth.atan2(d1, squareRoot) * 180.0 / (float) Math.PI));
                  f2 = Mth.clamp(Mth.wrapDegrees(f2), -this.maxTurnX, this.maxTurnX);
                  super.mob.setXRot(this.rotateTowards(super.mob.getXRot(), f2, 5.0F));
               }

               float f2 = Mth.cos(super.mob.getXRot() * (float) (Math.PI / 180.0));
               float sin = Mth.sin(super.mob.getXRot() * (float) (Math.PI / 180.0));
               super.mob.zza = f2 * f1;
               super.mob.yya = -sin * f1;
            } else {
               float abs = Math.abs(Mth.wrapDegrees(super.mob.getYRot() - f));
               float turningSpeedFactor = getTurningSpeedFactor(abs);
               super.mob.setSpeed(f1 * this.outsideWaterSpeedModifier * turningSpeedFactor);
            }
         }
      } else {
         super.mob.setSpeed(0.0F);
         super.mob.setXxa(0.0F);
         super.mob.setYya(0.0F);
         super.mob.setZza(0.0F);
      }
   }

   private static float getTurningSpeedFactor(float degreesToTurn) {
      return 1.0F - Mth.clamp((degreesToTurn - 10.0F) / 50.0F, 0.0F, 1.0F);
   }
}
