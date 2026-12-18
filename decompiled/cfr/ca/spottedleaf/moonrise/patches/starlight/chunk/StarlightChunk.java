/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.starlight.chunk;

import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;

public interface StarlightChunk {
    public SWMRNibbleArray[] starlight$getBlockNibbles();

    public void starlight$setBlockNibbles(SWMRNibbleArray[] var1);

    public SWMRNibbleArray[] starlight$getSkyNibbles();

    public void starlight$setSkyNibbles(SWMRNibbleArray[] var1);

    public boolean[] starlight$getSkyEmptinessMap();

    public void starlight$setSkyEmptinessMap(boolean[] var1);

    public boolean[] starlight$getBlockEmptinessMap();

    public void starlight$setBlockEmptinessMap(boolean[] var1);
}

