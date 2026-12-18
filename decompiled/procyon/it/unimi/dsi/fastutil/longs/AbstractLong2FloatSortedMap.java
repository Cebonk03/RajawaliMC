// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.floats.FloatCollection;

public abstract class AbstractLong2FloatSortedMap extends AbstractLong2FloatMap implements Long2FloatSortedMap
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractLong2FloatSortedMap() {
    }
    
    @Override
    public LongSortedSet keySet() {
        return (LongSortedSet)new AbstractLong2FloatSortedMap.KeySet(this);
    }
    
    @Override
    public FloatCollection values() {
        return (FloatCollection)new AbstractLong2FloatSortedMap.ValuesCollection(this);
    }
}
