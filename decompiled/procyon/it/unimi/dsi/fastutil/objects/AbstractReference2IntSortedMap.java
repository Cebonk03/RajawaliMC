// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;
import it.unimi.dsi.fastutil.ints.IntCollection;

public abstract class AbstractReference2IntSortedMap<K> extends AbstractReference2IntMap<K> implements Reference2IntSortedMap<K>
{
    private static final long serialVersionUID = -1773560792952436569L;
    
    protected AbstractReference2IntSortedMap() {
    }
    
    @Override
    public ReferenceSortedSet<K> keySet() {
        return (ReferenceSortedSet<K>)new AbstractReference2IntSortedMap.KeySet(this);
    }
    
    @Override
    public IntCollection values() {
        return (IntCollection)new AbstractReference2IntSortedMap.ValuesCollection(this);
    }
}
