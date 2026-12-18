package com.universeprojects.simd;

@Deprecated
public class SIMDDetection {
   public static boolean isEnabled = false;
   public static boolean testRun = false;

   @Deprecated
   public static boolean canEnable() {
      try {
         return SIMDChecker.canEnable();
      } catch (NoClassDefFoundError | Exception ignored) {
         return false;
      }
   }
}
