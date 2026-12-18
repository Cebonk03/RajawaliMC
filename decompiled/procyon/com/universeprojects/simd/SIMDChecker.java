// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.simd;

import jdk.incubator.vector.VectorSpecies;
import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.IntVector;

@Deprecated
public class SIMDChecker
{
    @Deprecated
    public static boolean canEnable() {
        try {
            SIMDDetection.testRun = true;
            final VectorSpecies<Integer> ISPEC = (VectorSpecies<Integer>)IntVector.SPECIES_PREFERRED;
            final VectorSpecies<Float> FSPEC = (VectorSpecies<Float>)FloatVector.SPECIES_PREFERRED;
            return ISPEC.elementSize() >= 2 && FSPEC.elementSize() >= 2;
        }
        catch (final NoClassDefFoundError | Exception ex) {
            return false;
        }
    }
}
