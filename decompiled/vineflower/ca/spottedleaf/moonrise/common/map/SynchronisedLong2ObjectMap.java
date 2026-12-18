package ca.spottedleaf.moonrise.common.map;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.function.BiFunction;

public final class SynchronisedLong2ObjectMap<V> {
   private final Long2ObjectLinkedOpenHashMap<V> map = new Long2ObjectLinkedOpenHashMap<>();
   private final int limit;

   public SynchronisedLong2ObjectMap(int limit) {
      this.limit = limit;
   }

   private void purgeEntries() {
      while (this.map.size() > this.limit) {
         this.map.removeLast();
      }
   }

   public V get(long key) {
      synchronized (this.map) {
         return this.map.getAndMoveToFirst(key);
      }
   }

   public V put(long key, V value) {
      synchronized (this.map) {
         V ret = this.map.putAndMoveToFirst(key, value);
         this.purgeEntries();
         return ret;
      }
   }

   public V compute(long key, BiFunction<? super Long, ? super V, ? extends V> remappingFunction) {
      synchronized (this.map) {
         this.map.compute(key, remappingFunction);
         V ret = this.map.getAndMoveToFirst(key);
         this.purgeEntries();
         return ret;
      }
   }
}
