/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jdk.incubator.vector.FloatVector
 *  jdk.incubator.vector.IntVector
 *  jdk.incubator.vector.VectorSpecies
 */
package com.universeprojects.simd;

import com.universeprojects.simd.SIMDDetection;
import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.IntVector;
import jdk.incubator.vector.VectorSpecies;

@Deprecated
public class SIMDChecker {
    private static transient /* synthetic */ String PkKsWkRYRb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public static boolean canEnable() {
        try {
            SIMDDetection.testRun = true;
            VectorSpecies ISPEC = IntVector.SPECIES_PREFERRED;
            VectorSpecies FSPEC = FloatVector.SPECIES_PREFERRED;
            return ISPEC.elementSize() >= 2 && FSPEC.elementSize() >= 2;
        }
        catch (Exception | NoClassDefFoundError throwable) {
            return false;
        }
    }
}

