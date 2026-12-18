package net.minecraft.world.phys.shapes;

import java.util.List;

// $VF: synthetic class
final class VoxelShape$$Lambda implements DiscreteVoxelShape.IntLineConsumer {
   private final List arg$1;
   private final double[] arg$2;
   private final double arg$3;
   private final double[] arg$4;
   private final double arg$5;
   private final double[] arg$6;
   private final double arg$7;

   private VoxelShape$$Lambda(List var1, double[] var2, double var3, double[] var5, double var6, double[] var8, double var9) {
      this.arg$1 = var1;
      this.arg$2 = var2;
      this.arg$3 = var3;
      this.arg$4 = var5;
      this.arg$5 = var6;
      this.arg$6 = var8;
      this.arg$7 = var9;
   }

   @Override
   public void consume(int var1, int var2, int var3, int var4, int var5, int var6) {
      VoxelShape.lambda$toAabbsUncached$0(
         this.arg$1, this.arg$2, this.arg$3, this.arg$4, this.arg$5, this.arg$6, this.arg$7, var1, var2, var3, var4, var5, var6
      );
   }
}
