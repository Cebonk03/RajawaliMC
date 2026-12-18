// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Set;
import java.util.Collection;

public abstract class AbstractLong2LongSortedMap extends AbstractLong2LongMap implements Long2LongSortedMap
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractLong2LongSortedMap() {
    }
    
    @Override
    public LongSortedSet keySet() {
        return (LongSortedSet)new AbstractLong2LongSortedMap.KeySet(this);
    }
    
    @Override
    public LongCollection values() {
        return (LongCollection)new AbstractLong2LongSortedMap.ValuesCollection(this);
    }
}
