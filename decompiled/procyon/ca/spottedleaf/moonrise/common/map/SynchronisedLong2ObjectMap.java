// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.map;

import java.util.function.BiFunction;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;

public final class SynchronisedLong2ObjectMap<V>
{
    private final Long2ObjectLinkedOpenHashMap<V> map;
    private final int limit;
    
    public SynchronisedLong2ObjectMap(final int limit) {
        this.map = new Long2ObjectLinkedOpenHashMap<V>();
        this.limit = limit;
    }
    
    private void purgeEntries() {
        while (this.map.size() > this.limit) {
            this.map.removeLast();
        }
    }
    
    public V get(final long key) {
        synchronized (this.map) {
            return this.map.getAndMoveToFirst(key);
        }
    }
    
    public V put(final long key, final V value) {
        synchronized (this.map) {
            final V ret = this.map.putAndMoveToFirst(key, value);
            this.purgeEntries();
            return ret;
        }
    }
    
    public V compute(final long key, final BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
        synchronized (this.map) {
            this.map.compute(key, remappingFunction);
            final V ret = this.map.getAndMoveToFirst(key);
            this.purgeEntries();
            return ret;
        }
    }
}
