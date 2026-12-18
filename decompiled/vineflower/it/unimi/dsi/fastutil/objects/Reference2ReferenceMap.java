package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public interface Reference2ReferenceMap<K, V> extends Reference2ReferenceFunction<K, V>, Map<K, V> {
   @Override
   int size();

   @Override
   default void clear() {
      throw new UnsupportedOperationException();
   }

   @Override
   void defaultReturnValue(V var1);

   @Override
   V defaultReturnValue();

   ObjectSet<Reference2ReferenceMap.Entry<K, V>> reference2ReferenceEntrySet();

   default ObjectSet<java.util.Map.Entry<K, V>> entrySet() {
      return this.reference2ReferenceEntrySet();
   }

   @Override
   default V put(K key, V value) {
      return Reference2ReferenceFunction.super.put(key, value);
   }

   @Override
   default V remove(Object key) {
      return Reference2ReferenceFunction.super.remove(key);
   }

   ReferenceSet<K> keySet();

   ReferenceCollection<V> values();

   @Override
   boolean containsKey(Object var1);

   @Override
   default V getOrDefault(Object key, V defaultValue) {
      V v;
      return (v = this.get(key)) == this.defaultReturnValue() && !this.containsKey(key) ? defaultValue : v;
   }

   @Override
   default V putIfAbsent(K key, V value) {
      V v = this.get(key);
      V drv = this.defaultReturnValue();
      if (v == drv && !this.containsKey(key)) {
         this.put(key, value);
         return drv;
      } else {
         return v;
      }
   }

   @Override
   default boolean remove(Object key, Object value) {
      V curValue = this.get(key);
      if (curValue == value && (curValue != this.defaultReturnValue() || this.containsKey(key))) {
         this.remove(key);
         return true;
      } else {
         return false;
      }
   }

   @Override
   default boolean replace(K key, V oldValue, V newValue) {
      V curValue = this.get(key);
      if (curValue == oldValue && (curValue != this.defaultReturnValue() || this.containsKey(key))) {
         this.put(key, newValue);
         return true;
      } else {
         return false;
      }
   }

   @Override
   default V replace(K key, V value) {
      return this.containsKey(key) ? this.put(key, value) : this.defaultReturnValue();
   }

   default V computeIfAbsent(K key, Reference2ReferenceFunction<? super K, ? extends V> mappingFunction) {
      Objects.requireNonNull(mappingFunction);
      V v = this.get(key);
      V drv = this.defaultReturnValue();
      if (v != drv || this.containsKey(key)) {
         return v;
      }

      if (!mappingFunction.containsKey(key)) {
         return drv;
      }

      V newValue = (V)mappingFunction.get(key);
      this.put(key, newValue);
      return newValue;
   }

   @Deprecated
   default V computeReferenceIfAbsentPartial(K key, Reference2ReferenceFunction<? super K, ? extends V> mappingFunction) {
      return this.computeIfAbsent(key, mappingFunction);
   }

   @Override
   default V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
      Objects.requireNonNull(remappingFunction);
      V oldValue = this.get(key);
      V drv = this.defaultReturnValue();
      if (oldValue == drv && !this.containsKey(key)) {
         return drv;
      } else {
         V newValue = (V)remappingFunction.apply(key, oldValue);
         if (newValue == null) {
            this.remove(key);
            return drv;
         } else {
            this.put(key, newValue);
            return newValue;
         }
      }
   }

   @Override
   default V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
      Objects.requireNonNull(remappingFunction);
      V oldValue = this.get(key);
      V drv = this.defaultReturnValue();
      boolean contained = oldValue != drv || this.containsKey(key);
      V newValue = (V)remappingFunction.apply(key, contained ? oldValue : null);
      if (newValue == null) {
         if (contained) {
            this.remove(key);
         }

         return drv;
      } else {
         this.put(key, newValue);
         return newValue;
      }
   }

   @Override
   default V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
      Objects.requireNonNull(remappingFunction);
      Objects.requireNonNull(value);
      V oldValue = this.get(key);
      V drv = this.defaultReturnValue();
      V newValue;
      if (oldValue == drv && !this.containsKey(key)) {
         newValue = value;
      } else {
         V mergedValue = (V)remappingFunction.apply(oldValue, value);
         if (mergedValue == null) {
            this.remove(key);
            return drv;
         }

         newValue = mergedValue;
      }

      this.put(key, newValue);
      return newValue;
   }

   @SafeVarargs
   static <K, V> Reference2ReferenceMap<K, V> ofEntries(Reference2ReferenceMap.Entry<K, V>... entries) {
      if (entries.length == 0) {
         return Reference2ReferenceMaps.EMPTY_MAP;
      }

      if (entries.length == 1) {
         return Reference2ReferenceMaps.singleton(entries[0].getKey(), entries[0].getValue());
      }

      if (entries.length > 8) {
         Reference2ReferenceMap<K, V> newMap = new Reference2ReferenceOpenHashMap<>(entries.length, 0.75F);

         for (Reference2ReferenceMap.Entry<K, V> entry : entries) {
            if (newMap.put(entry.getKey(), entry.getValue()) != null) {
               throw new IllegalArgumentException("duplicate key: " + entry.getKey());
            }
         }

         return Reference2ReferenceMaps.unmodifiable(newMap);
      } else {
         K[] keys = (K[])(new Object[entries.length]);
         V[] vals = (V[])(new Object[entries.length]);

         for (int i = 0; i < entries.length; i++) {
            Reference2ReferenceMap.Entry<K, V> entry = entries[i];
            keys[i] = entry.getKey();

            for (int j = 0; j < i; j++) {
               if (keys[j] == keys[i]) {
                  throw new IllegalArgumentException("duplicate key: " + keys[i]);
               }
            }

            vals[i] = entry.getValue();
         }

         return Reference2ReferenceMaps.unmodifiable(new Reference2ReferenceArrayMap<>(keys, vals, entries.length));
      }
   }

   static <K, V> Reference2ReferenceMap.Entry<K, V> entry(K key, V value) {
      return new AbstractReference2ReferenceMap.BasicEntry<>(key, value);
   }

   interface Entry<K, V> extends java.util.Map.Entry<K, V> {
   }

   interface FastEntrySet<K, V> extends ObjectSet<Reference2ReferenceMap.Entry<K, V>> {
      ObjectIterator<Reference2ReferenceMap.Entry<K, V>> fastIterator();

      default void fastForEach(Consumer<? super Reference2ReferenceMap.Entry<K, V>> consumer) {
         this.forEach(consumer);
      }
   }
}
