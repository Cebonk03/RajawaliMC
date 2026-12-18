// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.bytes.ByteCollection;

public abstract class AbstractObject2ByteSortedMap<K> extends AbstractObject2ByteMap<K> implements Object2ByteSortedMap<K>
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractObject2ByteSortedMap() {
    }
    
    @Override
    public ObjectSortedSet<K> keySet() {
        return (ObjectSortedSet<K>)new AbstractObject2ByteSortedMap.KeySet(this);
    }
    
    @Override
    public ByteCollection values() {
        return (ByteCollection)new AbstractObject2ByteSortedMap.ValuesCollection(this);
    }
}
