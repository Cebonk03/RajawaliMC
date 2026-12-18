package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

public class CubePointRange extends AbstractDoubleList {
   private final int size;
   private final double scale;

   public CubePointRange(int parts) {
      if (parts <= 0) {
         throw new IllegalArgumentException("Need at least 1 part");
      }

      this.size = parts + 1;
      this.scale = 1.0 / parts;
   }

   @Override
   public double getDouble(int value) {
      return value * this.scale;
   }

   @Override
   public int size() {
      return this.size;
   }
}
