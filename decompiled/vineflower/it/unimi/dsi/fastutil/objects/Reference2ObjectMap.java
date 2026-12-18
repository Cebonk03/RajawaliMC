package it.unimi.dsi.fastutil.objects;

import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public interface Reference2ObjectMap<K, V> extends Reference2ObjectFunction<K, V>, Map<K, V> {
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

   ObjectSet<Reference2ObjectMap.Entry<K, V>> reference2ObjectEntrySet();

   default ObjectSet<java.util.Map.Entry<K, V>> entrySet() {
      return this.reference2ObjectEntrySet();
   }

   @Override
   default V put(K key, V value) {
      return Reference2ObjectFunction.super.put(key, value);
   }

   @Override
   default V remove(Object key) {
      return Reference2ObjectFunction.super.remove(key);
   }

   ReferenceSet<K> keySet();

   ObjectCollection<V> values();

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
      if (Objects.equals(curValue, value) && (curValue != this.defaultReturnValue() || this.containsKey(key))) {
         this.remove(key);
         return true;
      } else {
         return false;
      }
   }

   @Override
   default boolean replace(K key, V oldValue, V newValue) {
      V curValue = this.get(key);
      if (Objects.equals(curValue, oldValue) && (curValue != this.defaultReturnValue() || this.containsKey(key))) {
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

   default V computeIfAbsent(K key, Reference2ObjectFunction<? super K, ? extends V> mappingFunction) {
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
   default V computeObjectIfAbsentPartial(K key, Reference2ObjectFunction<? super K, ? extends V> mappingFunction) {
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
   static <K, V> Reference2ObjectMap<K, V> ofEntries(Reference2ObjectMap.Entry<K, V>... entries) {
      if (entries.length == 0) {
         return Reference2ObjectMaps.EMPTY_MAP;
      }

      if (entries.length == 1) {
         return Reference2ObjectMaps.singleton(entries[0].getKey(), entries[0].getValue());
      }

      if (entries.length > 8) {
         Reference2ObjectMap<K, V> newMap = new Reference2ObjectOpenHashMap<>(entries.length, 0.75F);

         for (Reference2ObjectMap.Entry<K, V> entry : entries) {
            if (newMap.put(entry.getKey(), entry.getValue()) != null) {
               throw new IllegalArgumentException("duplicate key: " + entry.getKey());
            }
         }

         return Reference2ObjectMaps.unmodifiable(newMap);
      } else {
         K[] keys = (K[])(new Object[entries.length]);
         V[] vals = (V[])(new Object[entries.length]);

         for (int i = 0; i < entries.length; i++) {
            Reference2ObjectMap.Entry<K, V> entry = entries[i];
            keys[i] = entry.getKey();

            for (int j = 0; j < i; j++) {
               if (keys[j] == keys[i]) {
                  throw new IllegalArgumentException("duplicate key: " + keys[i]);
               }
            }

            vals[i] = entry.getValue();
         }

         return Reference2ObjectMaps.unmodifiable(new Reference2ObjectArrayMap<>(keys, vals, entries.length));
      }
   }

   static <K, V> Reference2ObjectMap.Entry<K, V> entry(K key, V value) {
      return new AbstractReference2ObjectMap.BasicEntry<>(key, value);
   }

   interface Entry<K, V> extends java.util.Map.Entry<K, V> {
   }

   interface FastEntrySet<K, V> extends ObjectSet<Reference2ObjectMap.Entry<K, V>> {
      ObjectIterator<Reference2ObjectMap.Entry<K, V>> fastIterator();

      default void fastForEach(Consumer<? super Reference2ObjectMap.Entry<K, V>> consumer) {
         this.forEach(consumer);
      }
   }
}
