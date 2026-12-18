package net.minecraft.world.entity;

import java.util.function.ToIntFunction;

// $VF: synthetic class
final class Pose$$Lambda implements ToIntFunction {
   private Pose$$Lambda() {
   }

   @Override
   public int applyAsInt(Object var1) {
      return ((Pose)var1).id();
   }
}
