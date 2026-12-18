// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Collection;
import java.util.Set;
import java.util.Comparator;
import it.unimi.dsi.fastutil.bytes.ByteCollection;
import java.util.Map;
import java.util.SortedMap;

public interface Object2ByteSortedMap<K> extends Object2ByteMap<K>, SortedMap<K, Byte>
{
    Object2ByteSortedMap<K> subMap(final K p0, final K p1);
    
    Object2ByteSortedMap<K> headMap(final K p0);
    
    Object2ByteSortedMap<K> tailMap(final K p0);
    
    @Deprecated
    default ObjectSortedSet<Map.Entry<K, Byte>> entrySet() {
        return (ObjectSortedSet<Map.Entry<K, Byte>>)this.object2ByteEntrySet();
    }
    
    ObjectSortedSet<Object2ByteMap.Entry<K>> object2ByteEntrySet();
    
    ObjectSortedSet<K> keySet();
    
    ByteCollection values();
    
    Comparator<? super K> comparator();
}
