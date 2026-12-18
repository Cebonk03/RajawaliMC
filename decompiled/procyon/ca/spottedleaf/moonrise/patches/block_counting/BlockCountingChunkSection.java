// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.block_counting;

import ca.spottedleaf.moonrise.common.list.ShortList;

public interface BlockCountingChunkSection
{
    boolean moonrise$hasSpecialCollidingBlocks();
    
    ShortList moonrise$getTickingBlockList();
}
