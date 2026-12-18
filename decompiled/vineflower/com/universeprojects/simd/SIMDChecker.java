package com.universeprojects.simd;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.IntVector;
import jdk.incubator.vector.VectorSpecies;

@Deprecated
public class SIMDChecker {
   @Deprecated
   public static boolean canEnable() {
      try {
         SIMDDetection.testRun = true;
         VectorSpecies<Integer> ISPEC = IntVector.SPECIES_PREFERRED;
         VectorSpecies<Float> FSPEC = FloatVector.SPECIES_PREFERRED;
         return ISPEC.elementSize() >= 2 && FSPEC.elementSize() >= 2;
      } catch (NoClassDefFoundError | Exception var2) {
         return false;
      }
   }
}
