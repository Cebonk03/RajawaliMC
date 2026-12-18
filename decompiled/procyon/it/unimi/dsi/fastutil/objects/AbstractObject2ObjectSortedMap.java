// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;

public abstract class AbstractObject2ObjectSortedMap<K, V> extends AbstractObject2ObjectMap<K, V> implements Object2ObjectSortedMap<K, V>
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractObject2ObjectSortedMap() {
    }
    
    @Override
    public ObjectSortedSet<K> keySet() {
        return (ObjectSortedSet<K>)new AbstractObject2ObjectSortedMap.KeySet(this);
    }
    
    @Override
    public ObjectCollection<V> values() {
        return (ObjectCollection<V>)new AbstractObject2ObjectSortedMap.ValuesCollection(this);
    }
}
