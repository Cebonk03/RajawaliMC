// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Comparator;
import java.util.Collection;
import java.util.Set;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.floats.FloatCollection;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.SortedMap;

public interface Long2FloatSortedMap extends Long2FloatMap, SortedMap<Long, Float>
{
    Long2FloatSortedMap subMap(final long p0, final long p1);
    
    Long2FloatSortedMap headMap(final long p0);
    
    Long2FloatSortedMap tailMap(final long p0);
    
    long firstLongKey();
    
    long lastLongKey();
    
    @Deprecated
    default Long2FloatSortedMap subMap(final Long from, final Long to) {
        return this.subMap((long)from, (long)to);
    }
    
    @Deprecated
    default Long2FloatSortedMap headMap(final Long to) {
        return this.headMap((long)to);
    }
    
    @Deprecated
    default Long2FloatSortedMap tailMap(final Long from) {
        return this.tailMap((long)from);
    }
    
    @Deprecated
    default Long firstKey() {
        return this.firstLongKey();
    }
    
    @Deprecated
    default Long lastKey() {
        return this.lastLongKey();
    }
    
    @Deprecated
    default ObjectSortedSet<Map.Entry<Long, Float>> entrySet() {
        return (ObjectSortedSet<Map.Entry<Long, Float>>)this.long2FloatEntrySet();
    }
    
    ObjectSortedSet<Long2FloatMap.Entry> long2FloatEntrySet();
    
    LongSortedSet keySet();
    
    FloatCollection values();
    
    LongComparator comparator();
}
