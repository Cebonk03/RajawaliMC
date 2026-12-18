package com.universeprojects.util;

public final class MathUtil {
   private MathUtil() {
   }

   public static long getCoordinateKey(int x, int z) {
      return (long)z << 32 | x & 4294967295L;
   }
}
