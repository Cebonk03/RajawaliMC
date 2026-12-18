/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  jdk.incubator.vector.FloatVector
 *  jdk.incubator.vector.IntVector
 *  jdk.incubator.vector.Vector
 *  jdk.incubator.vector.VectorMask
 *  jdk.incubator.vector.VectorSpecies
 */
package com.universeprojects.simd;

import java.awt.Color;
import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.IntVector;
import jdk.incubator.vector.Vector;
import jdk.incubator.vector.VectorMask;
import jdk.incubator.vector.VectorSpecies;
import org.bukkit.map.MapPalette;

@Deprecated
public class VectorMapPalette {
    private static final VectorSpecies<Integer> I_SPEC = IntVector.SPECIES_PREFERRED;
    private static final VectorSpecies<Float> F_SPEC = FloatVector.SPECIES_PREFERRED;
    private static transient /* synthetic */ String HdWhTvSMiW = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public static void matchColorVectorized(int[] in, byte[] out) {
        int i;
        int speciesLength = I_SPEC.length();
        for (i = 0; i < in.length - speciesLength; i += speciesLength) {
            float[] redsArr = new float[speciesLength];
            float[] bluesArr = new float[speciesLength];
            float[] greensArr = new float[speciesLength];
            int[] alphasArr = new int[speciesLength];
            for (int j = 0; j < speciesLength; ++j) {
                alphasArr[j] = in[i + j] >> 24 & 0xFF;
                redsArr[j] = in[i + j] >> 16 & 0xFF;
                greensArr[j] = in[i + j] >> 8 & 0xFF;
                bluesArr[j] = in[i + j] >> 0 & 0xFF;
            }
            IntVector alphas = IntVector.fromArray(I_SPEC, (int[])alphasArr, (int)0);
            FloatVector reds = FloatVector.fromArray(F_SPEC, (float[])redsArr, (int)0);
            FloatVector greens = FloatVector.fromArray(F_SPEC, (float[])greensArr, (int)0);
            FloatVector blues = FloatVector.fromArray(F_SPEC, (float[])bluesArr, (int)0);
            IntVector resultIndex = IntVector.zero(I_SPEC);
            VectorMask modificationMask = VectorMask.fromLong(I_SPEC, (long)-1L);
            modificationMask = modificationMask.and(alphas.lt(128).not());
            FloatVector bestDistances = FloatVector.broadcast(F_SPEC, (float)Float.MAX_VALUE);
            for (int c = 4; c < MapPalette.colors.length; ++c) {
                FloatVector compReds = FloatVector.broadcast(F_SPEC, (long)MapPalette.colors[c].getRed());
                FloatVector compGreens = FloatVector.broadcast(F_SPEC, (long)MapPalette.colors[c].getGreen());
                FloatVector compBlues = FloatVector.broadcast(F_SPEC, (long)MapPalette.colors[c].getBlue());
                FloatVector rMean = reds.add((Vector)compReds).div(2.0f);
                FloatVector rDiff = reds.sub((Vector)compReds);
                FloatVector gDiff = greens.sub((Vector)compGreens);
                FloatVector bDiff = blues.sub((Vector)compBlues);
                FloatVector weightR = rMean.div(256.0f).add(2.0f);
                FloatVector weightG = FloatVector.broadcast(F_SPEC, (float)4.0f);
                FloatVector weightB = FloatVector.broadcast(F_SPEC, (float)255.0f).sub((Vector)rMean).div(256.0f).add(2.0f);
                FloatVector distance = weightR.mul((Vector)rDiff).mul((Vector)rDiff).add((Vector)weightG.mul((Vector)gDiff).mul((Vector)gDiff)).add((Vector)weightB.mul((Vector)bDiff).mul((Vector)bDiff));
                VectorMask bestDistanceMask = distance.lt((Vector)bestDistances);
                bestDistances = bestDistances.blend((Vector)distance, bestDistanceMask);
                resultIndex = resultIndex.blend(c, bestDistanceMask.cast(I_SPEC).and(modificationMask));
            }
            for (int j = 0; j < speciesLength; ++j) {
                int index = resultIndex.lane(j);
                out[i + j] = (byte)(index < 128 ? index : -129 + (index - 127));
            }
        }
        while (i < in.length) {
            out[i] = MapPalette.matchColor(new Color(in[i], true));
            ++i;
        }
    }
}

