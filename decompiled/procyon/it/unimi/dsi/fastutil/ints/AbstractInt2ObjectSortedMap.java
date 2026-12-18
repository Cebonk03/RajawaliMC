// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.ints;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.ObjectCollection;

public abstract class AbstractInt2ObjectSortedMap<V> extends AbstractInt2ObjectMap<V> implements Int2ObjectSortedMap<V>
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractInt2ObjectSortedMap() {
    }
    
    @Override
    public IntSortedSet keySet() {
        return (IntSortedSet)new AbstractInt2ObjectSortedMap.KeySet(this);
    }
    
    @Override
    public ObjectCollection<V> values() {
        return (ObjectCollection<V>)new AbstractInt2ObjectSortedMap.ValuesCollection(this);
    }
}
