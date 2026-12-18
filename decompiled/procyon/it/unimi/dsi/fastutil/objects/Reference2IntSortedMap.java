// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import java.util.Set;
import java.util.Comparator;
import it.unimi.dsi.fastutil.ints.IntCollection;
import java.util.Map;
import java.util.SortedMap;

public interface Reference2IntSortedMap<K> extends Reference2IntMap<K>, SortedMap<K, Integer>
{
    Reference2IntSortedMap<K> subMap(final K p0, final K p1);
    
    Reference2IntSortedMap<K> headMap(final K p0);
    
    Reference2IntSortedMap<K> tailMap(final K p0);
    
    @Deprecated
    default ObjectSortedSet<Map.Entry<K, Integer>> entrySet() {
        return (ObjectSortedSet<Map.Entry<K, Integer>>)this.reference2IntEntrySet();
    }
    
    ObjectSortedSet<Reference2IntMap.Entry<K>> reference2IntEntrySet();
    
    ReferenceSortedSet<K> keySet();
    
    IntCollection values();
    
    Comparator<? super K> comparator();
    
    public interface FastSortedEntrySet<K> extends ObjectSortedSet<Reference2IntMap.Entry<K>>, FastEntrySet<K>
    {
        ObjectBidirectionalIterator<Reference2IntMap.Entry<K>> fastIterator();
        
        ObjectBidirectionalIterator<Reference2IntMap.Entry<K>> fastIterator(final Reference2IntMap.Entry<K> p0);
    }
}
