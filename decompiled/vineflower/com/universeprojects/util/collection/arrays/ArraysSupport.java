package com.universeprojects.util.collection.arrays;

public final class ArraysSupport {
   public static final int SOFT_MAX_ARRAY_LENGTH = 2147483639;

   private ArraysSupport() {
   }

   public static int newLength(int oldLength, int minGrowth, int prefGrowth) {
      int prefLength = oldLength + Math.max(minGrowth, prefGrowth);
      return 0 < prefLength && prefLength <= 2147483639 ? prefLength : hugeLength(oldLength, minGrowth);
   }

   private static int hugeLength(int oldLength, int minGrowth) {
      int minLength = oldLength + minGrowth;
      if (minLength < 0) {
         throw new OutOfMemoryError("Required array length " + oldLength + " + " + minGrowth + " is too large");
      } else {
         return minLength <= 2147483639 ? 2147483639 : minLength;
      }
   }
}
