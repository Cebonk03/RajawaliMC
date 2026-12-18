// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;

interface IndexMerger
{
    DoubleList getList();
    
    boolean forMergedIndexes(final IndexConsumer p0);
    
    int size();
    
    public interface IndexConsumer
    {
        boolean merge(final int p0, final int p1, final int p2);
    }
}
