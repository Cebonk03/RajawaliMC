// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.ints.IntCollection;

public abstract class AbstractObject2IntSortedMap<K> extends AbstractObject2IntMap<K> implements Object2IntSortedMap<K>
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractObject2IntSortedMap() {
    }
    
    @Override
    public ObjectSortedSet<K> keySet() {
        return (ObjectSortedSet<K>)new AbstractObject2IntSortedMap.KeySet(this);
    }
    
    @Override
    public IntCollection values() {
        return (IntCollection)new AbstractObject2IntSortedMap.ValuesCollection(this);
    }
}
