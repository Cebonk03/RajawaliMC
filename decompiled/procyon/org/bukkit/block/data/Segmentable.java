// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

public interface Segmentable extends BlockData
{
    int getSegmentAmount();
    
    void setSegmentAmount(final int p0);
    
    int getMinimumSegmentAmount();
    
    int getMaximumSegmentAmount();
}
