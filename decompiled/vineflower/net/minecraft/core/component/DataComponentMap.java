package net.minecraft.core.component;

import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.universeprojects.registry.modifiers.stable.impl.DataComponentModifeir;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.AbstractSet;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterators;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.jspecify.annotations.Nullable;

public interface DataComponentMap extends Iterable<TypedDataComponent<?>>, DataComponentGetter {
   DataComponentMap EMPTY = new DataComponentMap() {
      @Override
      public <T> @Nullable T get(DataComponentType<? extends T> component) {
         return null;
      }

      @Override
      public Set<DataComponentType<?>> keySet() {
         return Set.of();
      }

      @Override
      public Iterator<TypedDataComponent<?>> iterator() {
         return Collections.emptyIterator();
      }
   };
   Codec<DataComponentMap> CODEC = makeCodecFromMap(DataComponentType.VALUE_MAP_CODEC);

   static Codec<DataComponentMap> makeCodec(Codec<DataComponentType<?>> codec) {
      return makeCodecFromMap(Codec.dispatchedMap(codec, DataComponentType::codecOrThrow));
   }

   static Codec<DataComponentMap> makeCodecFromMap(Codec<Map<DataComponentType<?>, Object>> codec) {
      return codec.flatComapMap(DataComponentMap.Builder::buildFromMapTrusted, map -> {
         int size = map.size();
         if (size == 0) {
            return DataResult.success(Reference2ObjectMaps.emptyMap());
         }

         Reference2ObjectMap<DataComponentType<?>, Object> map1 = new Reference2ObjectArrayMap<>(size);

         for (TypedDataComponent<?> typedDataComponent : map) {
            if (!typedDataComponent.type().isTransient()) {
               map1.put(typedDataComponent.type(), typedDataComponent.value());
            }
         }

         return DataResult.success(map1);
      });
   }

   static DataComponentMap composite(final DataComponentMap map1, final DataComponentMap map2) {
      return new DataComponentMap() {
         @Override
         public <T> @Nullable T get(DataComponentType<? extends T> component) {
            T object = map2.get(component);
            return object != null ? object : map1.get(component);
         }

         @Override
         public Set<DataComponentType<?>> keySet() {
            return Sets.union(map1.keySet(), map2.keySet());
         }
      };
   }

   static DataComponentMap.Builder builder() {
      return new DataComponentMap.Builder();
   }

   Set<DataComponentType<?>> keySet();

   default boolean has(DataComponentType<?> component) {
      return this.get(component) != null;
   }

   @Override
   default Iterator<TypedDataComponent<?>> iterator() {
      return Iterators.transform(this.keySet().iterator(), dataComponentType -> Objects.requireNonNull(this.getTyped((DataComponentType<?>)dataComponentType)));
   }

   default Stream<TypedDataComponent<?>> stream() {
      return StreamSupport.stream(Spliterators.spliterator(this.iterator(), this.size(), 1345), false);
   }

   default int size() {
      return this.keySet().size();
   }

   default boolean isEmpty() {
      return this.size() == 0;
   }

   default DataComponentMap filter(final Predicate<DataComponentType<?>> predicate) {
      return new DataComponentMap() {
         @Override
         public <T> @Nullable T get(DataComponentType<? extends T> component) {
            return predicate.test(component) ? DataComponentMap.this.get(component) : null;
         }

         @Override
         public Set<DataComponentType<?>> keySet() {
            return Sets.filter(DataComponentMap.this.keySet(), predicate::test);
         }
      };
   }

   class Builder {
      private final Reference2ObjectMap<DataComponentType<?>, Object> map = new Reference2ObjectArrayMap<>();

      Builder() {
      }

      public <T> DataComponentMap.Builder set(DataComponentType<T> component, @Nullable T value) {
         this.setUnchecked(component, value);
         return this;
      }

      <T> void setUnchecked(DataComponentType<T> component, @Nullable Object value) {
         if (value != null) {
            this.map.put(component, value);
         } else {
            this.map.remove(component);
         }
      }

      public DataComponentMap.Builder addAll(DataComponentMap components) {
         for (TypedDataComponent<?> typedDataComponent : components) {
            this.map.put(typedDataComponent.type(), typedDataComponent.value());
         }

         return this;
      }

      public DataComponentMap build() {
         return buildFromMapTrusted(this.map);
      }

      private static DataComponentMap buildFromMapTrusted(Map<DataComponentType<?>, Object> map) {
         if (map.isEmpty()) {
            return DataComponentMap.EMPTY;
         }

         DataComponentType[] componentTypes = new DataComponentType[DataComponentModifeir.DATA_COMPONENTS];
         Object[] componentValues = new Object[DataComponentModifeir.DATA_COMPONENTS];
         IntArrayList liveIndices = new IntArrayList(map.size());

         for (Entry<DataComponentType<?>, Object> entry : map.entrySet()) {
            DataComponentType<?> componentType = entry.getKey();
            int index = componentType.componentIndex();
            componentTypes[index] = componentType;
            componentValues[index] = entry.getValue();
            liveIndices.add(index);
         }

         return new DataComponentMap.Builder.SimpleMap(
            map.size() < 8 ? new Reference2ObjectArrayMap<>(map) : new Reference2ObjectOpenHashMap<>(map), componentTypes, componentValues, liveIndices
         );
      }

      record SimpleMap(
         Reference2ObjectMap<DataComponentType<?>, Object> map, DataComponentType[] componentTypes, Object[] componentValues, IntArrayList liveIndices
      ) implements DataComponentMap {
         @Override
         public <T> @Nullable T get(DataComponentType<? extends T> component) {
            return (T)this.componentValues[component.componentIndex()];
         }

         @Override
         public boolean has(DataComponentType<?> component) {
            return this.componentTypes[component.componentIndex()] != null;
         }

         @Override
         public Set<DataComponentType<?>> keySet() {
            return new DataComponentMap.Builder.SimpleMap.KeySet();
         }

         @Override
         public Iterator<TypedDataComponent<?>> iterator() {
            return new DataComponentMap.Builder.SimpleMap.Itr();
         }

         @Override
         public int size() {
            return this.liveIndices.size();
         }

         @Override
         public String toString() {
            int len = this.liveIndices.size();
            if (len == 0) {
               return "{}";
            }

            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append('{');
            boolean first = true;

            for (int itr = 0; itr < len; itr++) {
               if (!first) {
                  stringBuilder.append(", ");
               } else {
                  first = false;
               }

               int idx = this.liveIndices.getInt(itr);
               stringBuilder.append(this.componentTypes[idx]).append('=').append(this.componentValues[idx]);
            }

            stringBuilder.append('}');
            return stringBuilder.toString();
         }

         private final class Itr implements Iterator<TypedDataComponent<?>> {
            private int cursor = 0;
            private int lastReturnedIndex = -1;

            @Override
            public boolean hasNext() {
               return this.cursor < SimpleMap.this.liveIndices.size();
            }

            public TypedDataComponent<?> next() {
               this.lastReturnedIndex = SimpleMap.this.liveIndices.getInt(this.cursor++);
               return TypedDataComponent.createUnchecked(
                  SimpleMap.this.componentTypes[this.lastReturnedIndex], SimpleMap.this.componentValues[this.lastReturnedIndex]
               );
            }

            @Override
            public void remove() {
               SimpleMap.this.componentTypes[this.lastReturnedIndex] = null;
               SimpleMap.this.componentValues[this.lastReturnedIndex] = null;
               int densePos = --this.cursor;
               int last = SimpleMap.this.liveIndices.size() - 1;
               if (densePos != last) {
                  SimpleMap.this.liveIndices.set(densePos, SimpleMap.this.liveIndices.getInt(last));
               }

               SimpleMap.this.liveIndices.removeInt(last);
               this.lastReturnedIndex = -1;
            }
         }

         private final class KeySet extends AbstractSet<DataComponentType<?>> {
            @Override
            public Iterator<DataComponentType<?>> iterator() {
               return new Iterator<DataComponentType<?>>() {
                  private int cursor = 0;
                  private int lastReturnedIndex = -1;

                  @Override
                  public boolean hasNext() {
                     return this.cursor < SimpleMap.this.liveIndices.size();
                  }

                  public DataComponentType<?> next() {
                     this.lastReturnedIndex = SimpleMap.this.liveIndices.getInt(this.cursor++);
                     return SimpleMap.this.componentTypes[this.lastReturnedIndex];
                  }

                  @Override
                  public void remove() {
                     SimpleMap.this.componentTypes[this.lastReturnedIndex] = null;
                     SimpleMap.this.componentValues[this.lastReturnedIndex] = null;
                     int removeAt = this.cursor - 1;
                     int last = SimpleMap.this.liveIndices.size() - 1;
                     if (removeAt != last) {
                        SimpleMap.this.liveIndices.set(removeAt, SimpleMap.this.liveIndices.getInt(last));
                     }

                     SimpleMap.this.liveIndices.removeInt(last);
                     this.cursor--;
                     this.lastReturnedIndex = -1;
                  }
               };
            }

            @Override
            public int size() {
               return SimpleMap.this.liveIndices.size();
            }

            @Override
            public boolean contains(Object o) {
               return o instanceof DataComponentType<?> dataComponentType ? SimpleMap.this.componentTypes[dataComponentType.componentIndex()] != null : false;
            }

            @Override
            public boolean remove(Object o) {
               if (o instanceof DataComponentType<?> dataComponentType) {
                  int idx = dataComponentType.componentIndex();
                  if (SimpleMap.this.componentValues[idx] == null) {
                     return false;
                  }

                  SimpleMap.this.componentValues[idx] = null;

                  for (int liveIndex : SimpleMap.this.liveIndices) {
                     if (liveIndex == idx) {
                        SimpleMap.this.liveIndices.removeInt(liveIndex);
                        return true;
                     }
                  }

                  return false;
               } else {
                  return false;
               }
            }
         }
      }
   }
}
