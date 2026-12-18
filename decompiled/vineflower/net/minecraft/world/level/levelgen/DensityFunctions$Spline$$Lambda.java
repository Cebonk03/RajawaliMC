package net.minecraft.world.level.levelgen;

import net.minecraft.util.CubicSpline;

// $VF: synthetic class
final class DensityFunctions$Spline$$Lambda implements CubicSpline.CoordinateVisitor {
   private final DensityFunction.Visitor arg$1;

   private DensityFunctions$Spline$$Lambda(DensityFunction.Visitor var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object visit(Object var1) {
      return DensityFunctions.Spline.lambda$mapAll$0(this.arg$1, (DensityFunctions.Spline.Coordinate)var1);
   }
}
