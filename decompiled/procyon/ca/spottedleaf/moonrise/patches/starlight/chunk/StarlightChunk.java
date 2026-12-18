// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.chunk;

import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;

public interface StarlightChunk
{
    SWMRNibbleArray[] starlight$getBlockNibbles();
    
    void starlight$setBlockNibbles(final SWMRNibbleArray[] p0);
    
    SWMRNibbleArray[] starlight$getSkyNibbles();
    
    void starlight$setSkyNibbles(final SWMRNibbleArray[] p0);
    
    boolean[] starlight$getSkyEmptinessMap();
    
    void starlight$setSkyEmptinessMap(final boolean[] p0);
    
    boolean[] starlight$getBlockEmptinessMap();
    
    void starlight$setBlockEmptinessMap(final boolean[] p0);
}
