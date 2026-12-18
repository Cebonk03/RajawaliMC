// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.component;

import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.AbstractSet;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import com.universeprojects.registry.modifiers.stable.impl.DataComponentModifeir;
import java.util.Collections;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;
import java.util.Spliterators;
import java.util.stream.Stream;
import com.google.common.collect.Iterators;
import java.util.Objects;
import com.google.common.collect.Sets;
import java.util.Set;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import java.util.function.Function;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import com.mojang.serialization.DataResult;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMaps;
import java.util.Map;
import com.mojang.serialization.Codec;

public interface DataComponentMap extends Iterable<TypedDataComponent<?>>, DataComponentGetter
{
    public static final DataComponentMap EMPTY = new DataComponentMap() {
        @Override
        public <T> T get(final DataComponentType<? extends T> component) {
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
    public static final Codec<DataComponentMap> CODEC = makeCodecFromMap(DataComponentType.VALUE_MAP_CODEC);
    
    default Codec<DataComponentMap> makeCodec(final Codec<DataComponentType<?>> codec) {
        return makeCodecFromMap(Codec.dispatchedMap(codec, DataComponentType::codecOrThrow));
    }
    
    default Codec<DataComponentMap> makeCodecFromMap(final Codec<Map<DataComponentType<?>, Object>> codec) {
        return codec.flatComapMap((Function<? super Map<DataComponentType<?>, Object>, ? extends DataComponentMap>)Builder::buildFromMapTrusted, map -> {
            final int size = map.size();
            if (size == 0) {
                return DataResult.success(Reference2ObjectMaps.emptyMap());
            }
            else {
                final Reference2ObjectMap<DataComponentType<?>, Object> map2 = new Reference2ObjectArrayMap<DataComponentType<?>, Object>(size);
                map.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final TypedDataComponent<?> typedDataComponent = iterator.next();
                    if (!typedDataComponent.type().isTransient()) {
                        map2.put(typedDataComponent.type(), typedDataComponent.value());
                    }
                }
                return (DataResult<Reference2ObjectMap<Object, Object>>)DataResult.success(map2);
            }
        });
    }
    
    default DataComponentMap composite(final DataComponentMap map1, final DataComponentMap map2) {
        return new DataComponentMap() {
            @Override
            public <T> T get(final DataComponentType<? extends T> component) {
                final T object = map2.get(component);
                return (object != null) ? object : map1.get(component);
            }
            
            @Override
            public Set<DataComponentType<?>> keySet() {
                return (Set<DataComponentType<?>>)Sets.union((Set<?>)map1.keySet(), (Set<?>)map2.keySet());
            }
        };
    }
    
    default Builder builder() {
        return new Builder();
    }
    
    Set<DataComponentType<?>> keySet();
    
    default boolean has(final DataComponentType<?> component) {
        return this.get(component) != null;
    }
    
    default Iterator<TypedDataComponent<?>> iterator() {
        return Iterators.transform(this.keySet().iterator(), dataComponentType -> Objects.requireNonNull(this.getTyped((DataComponentType<Object>)dataComponentType)));
    }
    
    default Stream<TypedDataComponent<?>> stream() {
        return StreamSupport.stream(Spliterators.spliterator((Iterator<? extends TypedDataComponent<?>>)this.iterator(), (long)this.size(), 1345), false);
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
            public <T> T get(final DataComponentType<? extends T> component) {
                return predicate.test(component) ? DataComponentMap.this.get(component) : null;
            }
            
            @Override
            public Set<DataComponentType<?>> keySet() {
                final Set<DataComponentType<?>> keySet = DataComponentMap.this.keySet();
                final Predicate val$predicate = predicate;
                Objects.requireNonNull(val$predicate);
                return Sets.filter(keySet, val$predicate::test);
            }
        };
    }
    
    public static class Builder
    {
        private final Reference2ObjectMap<DataComponentType<?>, Object> map;
        
        Builder() {
            this.map = new Reference2ObjectArrayMap<DataComponentType<?>, Object>();
        }
        
        public <T> Builder set(final DataComponentType<T> component, final T value) {
            this.setUnchecked(component, value);
            return this;
        }
        
         <T> void setUnchecked(final DataComponentType<T> component, final Object value) {
            if (value != null) {
                this.map.put(component, value);
            }
            else {
                this.map.remove(component);
            }
        }
        
        public Builder addAll(final DataComponentMap components) {
            for (final TypedDataComponent<?> typedDataComponent : components) {
                this.map.put(typedDataComponent.type(), typedDataComponent.value());
            }
            return this;
        }
        
        public DataComponentMap build() {
            return buildFromMapTrusted(this.map);
        }
        
        private static DataComponentMap buildFromMapTrusted(final Map<DataComponentType<?>, Object> map) {
            if (map.isEmpty()) {
                return DataComponentMap.EMPTY;
            }
            final DataComponentType[] componentTypes = new DataComponentType[DataComponentModifeir.DATA_COMPONENTS];
            final Object[] componentValues = new Object[DataComponentModifeir.DATA_COMPONENTS];
            final IntArrayList liveIndices = new IntArrayList(map.size());
            for (final Map.Entry<DataComponentType<?>, Object> entry : map.entrySet()) {
                final DataComponentType<?> componentType = entry.getKey();
                final int index = componentType.componentIndex();
                componentTypes[index] = componentType;
                componentValues[index] = entry.getValue();
                liveIndices.add(index);
            }
            return new SimpleMap((Reference2ObjectMap<DataComponentType<?>, Object>)((map.size() < 8) ? new Reference2ObjectArrayMap<Object, Object>(map) : new Reference2ObjectOpenHashMap<Object, Object>(map)), componentTypes, componentValues, liveIndices);
        }
        
        record SimpleMap(Reference2ObjectMap<DataComponentType<?>, Object> map, DataComponentType[] componentTypes, Object[] componentValues, IntArrayList liveIndices) implements DataComponentMap {
            @Override
            public <T> T get(final DataComponentType<? extends T> component) {
                return (T)this.componentValues[component.componentIndex()];
            }
            
            @Override
            public boolean has(final DataComponentType<?> component) {
                return this.componentTypes[component.componentIndex()] != null;
            }
            
            @Override
            public Set<DataComponentType<?>> keySet() {
                return new KeySet();
            }
            
            @Override
            public Iterator<TypedDataComponent<?>> iterator() {
                return new Itr();
            }
            
            @Override
            public int size() {
                return this.liveIndices.size();
            }
            
            @Override
            public String toString() {
                final int len = this.liveIndices.size();
                if (len == 0) {
                    return "{}";
                }
                final StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append('{');
                boolean first = true;
                for (int itr = 0; itr < len; ++itr) {
                    if (!first) {
                        stringBuilder.append(", ");
                    }
                    else {
                        first = false;
                    }
                    final int idx = this.liveIndices.getInt(itr);
                    stringBuilder.append(this.componentTypes[idx]).append('=').append(this.componentValues[idx]);
                }
                stringBuilder.append('}');
                return stringBuilder.toString();
            }
            
            private final class Itr implements Iterator<TypedDataComponent<?>>
            {
                private int cursor;
                private int lastReturnedIndex;
                
                private Itr() {
                    this.cursor = 0;
                    this.lastReturnedIndex = -1;
                }
                
                @Override
                public boolean hasNext() {
                    return this.cursor < SimpleMap.this.liveIndices.size();
                }
                
                @Override
                public TypedDataComponent<?> next() {
                    this.lastReturnedIndex = SimpleMap.this.liveIndices.getInt(this.cursor++);
                    return TypedDataComponent.createUnchecked((DataComponentType<?>)SimpleMap.this.componentTypes[this.lastReturnedIndex], SimpleMap.this.componentValues[this.lastReturnedIndex]);
                }
                
                @Override
                public void remove() {
                    SimpleMap.this.componentTypes[this.lastReturnedIndex] = null;
                    SimpleMap.this.componentValues[this.lastReturnedIndex] = null;
                    final int cursor = this.cursor - 1;
                    this.cursor = cursor;
                    final int densePos = cursor;
                    final int last = SimpleMap.this.liveIndices.size() - 1;
                    if (densePos != last) {
                        SimpleMap.this.liveIndices.set(densePos, SimpleMap.this.liveIndices.getInt(last));
                    }
                    SimpleMap.this.liveIndices.removeInt(last);
                    this.lastReturnedIndex = -1;
                }
            }
            
            private final class KeySet extends AbstractSet<DataComponentType<?>>
            {
                @Override
                public Iterator<DataComponentType<?>> iterator() {
                    return new Iterator<DataComponentType<?>>() {
                        private int cursor = 0;
                        private int lastReturnedIndex = -1;
                        
                        @Override
                        public boolean hasNext() {
                            return this.cursor < SimpleMap.this.liveIndices.size();
                        }
                        
                        @Override
                        public DataComponentType<?> next() {
                            this.lastReturnedIndex = SimpleMap.this.liveIndices.getInt(this.cursor++);
                            return SimpleMap.this.componentTypes[this.lastReturnedIndex];
                        }
                        
                        @Override
                        public void remove() {
                            SimpleMap.this.componentTypes[this.lastReturnedIndex] = null;
                            SimpleMap.this.componentValues[this.lastReturnedIndex] = null;
                            final int removeAt = this.cursor - 1;
                            final int last = SimpleMap.this.liveIndices.size() - 1;
                            if (removeAt != last) {
                                SimpleMap.this.liveIndices.set(removeAt, SimpleMap.this.liveIndices.getInt(last));
                            }
                            SimpleMap.this.liveIndices.removeInt(last);
                            --this.cursor;
                            this.lastReturnedIndex = -1;
                        }
                    };
                }
                
                @Override
                public int size() {
                    return SimpleMap.this.liveIndices.size();
                }
                
                @Override
                public boolean contains(final Object o) {
                    if (o instanceof DataComponentType) {
                        final DataComponentType<?> dataComponentType = (DataComponentType<?>)o;
                        return SimpleMap.this.componentTypes[dataComponentType.componentIndex()] != null;
                    }
                    return false;
                }
                
                @Override
                public boolean remove(final Object o) {
                    if (!(o instanceof DataComponentType)) {
                        return false;
                    }
                    final DataComponentType<?> dataComponentType = (DataComponentType<?>)o;
                    final int idx = dataComponentType.componentIndex();
                    if (SimpleMap.this.componentValues[idx] == null) {
                        return false;
                    }
                    SimpleMap.this.componentValues[idx] = null;
                    for (final int liveIndex : SimpleMap.this.liveIndices) {
                        if (liveIndex == idx) {
                            SimpleMap.this.liveIndices.removeInt(liveIndex);
                            return true;
                        }
                    }
                    return false;
                }
            }
        }
    }
}
