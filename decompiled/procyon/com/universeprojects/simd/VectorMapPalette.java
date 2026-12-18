// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.simd;

import java.awt.Color;
import jdk.incubator.vector.Vector;
import org.bukkit.map.MapPalette;
import jdk.incubator.vector.VectorMask;
import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.IntVector;
import jdk.incubator.vector.VectorSpecies;

@Deprecated
public class VectorMapPalette
{
    private static final VectorSpecies<Integer> I_SPEC;
    private static final VectorSpecies<Float> F_SPEC;
    
    @Deprecated
    public static void matchColorVectorized(final int[] in, final byte[] out) {
        int speciesLength;
        int i;
        for (speciesLength = VectorMapPalette.I_SPEC.length(), i = 0; i < in.length - speciesLength; i += speciesLength) {
            final float[] redsArr = new float[speciesLength];
            final float[] bluesArr = new float[speciesLength];
            final float[] greensArr = new float[speciesLength];
            final int[] alphasArr = new int[speciesLength];
            for (int j = 0; j < speciesLength; ++j) {
                alphasArr[j] = (in[i + j] >> 24 & 0xFF);
                redsArr[j] = (float)(in[i + j] >> 16 & 0xFF);
                greensArr[j] = (float)(in[i + j] >> 8 & 0xFF);
                bluesArr[j] = (float)(in[i + j] >> 0 & 0xFF);
            }
            final IntVector alphas = IntVector.fromArray((VectorSpecies)VectorMapPalette.I_SPEC, alphasArr, 0);
            final FloatVector reds = FloatVector.fromArray((VectorSpecies)VectorMapPalette.F_SPEC, redsArr, 0);
            final FloatVector greens = FloatVector.fromArray((VectorSpecies)VectorMapPalette.F_SPEC, greensArr, 0);
            final FloatVector blues = FloatVector.fromArray((VectorSpecies)VectorMapPalette.F_SPEC, bluesArr, 0);
            IntVector resultIndex = IntVector.zero((VectorSpecies)VectorMapPalette.I_SPEC);
            VectorMask<Integer> modificationMask = (VectorMask<Integer>)VectorMask.fromLong((VectorSpecies)VectorMapPalette.I_SPEC, -1L);
            modificationMask = (VectorMask<Integer>)modificationMask.and(alphas.lt(128).not());
            FloatVector bestDistances = FloatVector.broadcast((VectorSpecies)VectorMapPalette.F_SPEC, Float.MAX_VALUE);
            for (int c = 4; c < MapPalette.colors.length; ++c) {
                final FloatVector compReds = FloatVector.broadcast((VectorSpecies)VectorMapPalette.F_SPEC, (long)MapPalette.colors[c].getRed());
                final FloatVector compGreens = FloatVector.broadcast((VectorSpecies)VectorMapPalette.F_SPEC, (long)MapPalette.colors[c].getGreen());
                final FloatVector compBlues = FloatVector.broadcast((VectorSpecies)VectorMapPalette.F_SPEC, (long)MapPalette.colors[c].getBlue());
                final FloatVector rMean = reds.add((Vector)compReds).div(2.0f);
                final FloatVector rDiff = reds.sub((Vector)compReds);
                final FloatVector gDiff = greens.sub((Vector)compGreens);
                final FloatVector bDiff = blues.sub((Vector)compBlues);
                final FloatVector weightR = rMean.div(256.0f).add(2.0f);
                final FloatVector weightG = FloatVector.broadcast((VectorSpecies)VectorMapPalette.F_SPEC, 4.0f);
                final FloatVector weightB = FloatVector.broadcast((VectorSpecies)VectorMapPalette.F_SPEC, 255.0f).sub((Vector)rMean).div(256.0f).add(2.0f);
                final FloatVector distance = weightR.mul((Vector)rDiff).mul((Vector)rDiff).add((Vector)weightG.mul((Vector)gDiff).mul((Vector)gDiff)).add((Vector)weightB.mul((Vector)bDiff).mul((Vector)bDiff));
                final VectorMask<Float> bestDistanceMask = (VectorMask<Float>)distance.lt((Vector)bestDistances);
                bestDistances = bestDistances.blend((Vector)distance, (VectorMask)bestDistanceMask);
                resultIndex = resultIndex.blend(c, bestDistanceMask.cast((VectorSpecies)VectorMapPalette.I_SPEC).and((VectorMask)modificationMask));
            }
            for (int k = 0; k < speciesLength; ++k) {
                final int index = resultIndex.lane(k);
                out[i + k] = (byte)((index < 128) ? index : (-129 + (index - 127)));
            }
        }
        while (i < in.length) {
            out[i] = MapPalette.matchColor(new Color(in[i], true));
            ++i;
        }
    }
    
    static {
        I_SPEC = IntVector.SPECIES_PREFERRED;
        F_SPEC = FloatVector.SPECIES_PREFERRED;
    }
}
