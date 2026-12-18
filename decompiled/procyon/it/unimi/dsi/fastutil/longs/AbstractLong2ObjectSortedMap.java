// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectCollection;

public abstract class AbstractLong2ObjectSortedMap<V> extends AbstractLong2ObjectMap<V> implements Long2ObjectSortedMap<V>
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractLong2ObjectSortedMap() {
    }
    
    @Override
    public LongSortedSet keySet() {
        return (LongSortedSet)new AbstractLong2ObjectSortedMap.KeySet(this);
    }
    
    @Override
    public ObjectCollection<V> values() {
        return (ObjectCollection<V>)new AbstractLong2ObjectSortedMap.ValuesCollection(this);
    }
}
