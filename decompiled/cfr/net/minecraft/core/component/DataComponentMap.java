/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.core.component;

import com.google.common.collect.Iterators;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.universeprojects.registry.modifiers.stable.impl.DataComponentModifeir;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntListIterator;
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
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import org.jspecify.annotations.Nullable;

public interface DataComponentMap
extends Iterable<TypedDataComponent<?>>,
DataComponentGetter {
    public static final DataComponentMap EMPTY = new DataComponentMap(){
        private static transient /* synthetic */ String xNloPGntAL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
    public static final Codec<DataComponentMap> CODEC = DataComponentMap.makeCodecFromMap(DataComponentType.VALUE_MAP_CODEC);

    public static Codec<DataComponentMap> makeCodec(Codec<DataComponentType<?>> codec) {
        return DataComponentMap.makeCodecFromMap(Codec.dispatchedMap(codec, DataComponentType::codecOrThrow));
    }

    public static Codec<DataComponentMap> makeCodecFromMap(Codec<Map<DataComponentType<?>, Object>> codec) {
        return codec.flatComapMap(Builder::buildFromMapTrusted, map -> {
            int size = map.size();
            if (size == 0) {
                return DataResult.success(Reference2ObjectMaps.emptyMap());
            }
            Reference2ObjectArrayMap map1 = new Reference2ObjectArrayMap(size);
            for (TypedDataComponent<?> typedDataComponent : map) {
                if (typedDataComponent.type().isTransient()) continue;
                map1.put(typedDataComponent.type(), typedDataComponent.value());
            }
            return DataResult.success(map1);
        });
    }

    public static DataComponentMap composite(final DataComponentMap map1, final DataComponentMap map2) {
        return new DataComponentMap(){
            private static transient /* synthetic */ String KXYIhwgqwA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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

    public static Builder builder() {
        return new Builder();
    }

    public Set<DataComponentType<?>> keySet();

    default public boolean has(DataComponentType<?> component) {
        return this.get(component) != null;
    }

    @Override
    default public Iterator<TypedDataComponent<?>> iterator() {
        return Iterators.transform(this.keySet().iterator(), dataComponentType -> Objects.requireNonNull(this.getTyped(dataComponentType)));
    }

    default public Stream<TypedDataComponent<?>> stream() {
        return StreamSupport.stream(Spliterators.spliterator(this.iterator(), (long)this.size(), 1345), false);
    }

    default public int size() {
        return this.keySet().size();
    }

    default public boolean isEmpty() {
        return this.size() == 0;
    }

    default public DataComponentMap filter(final Predicate<DataComponentType<?>> predicate) {
        return new DataComponentMap(){
            private static transient /* synthetic */ String nezMwcoTuB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public <T> @Nullable T get(DataComponentType<? extends T> component) {
                return predicate.test(component) ? (T)DataComponentMap.this.get(component) : null;
            }

            @Override
            public Set<DataComponentType<?>> keySet() {
                return Sets.filter(DataComponentMap.this.keySet(), predicate::test);
            }
        };
    }

    public static class Builder {
        private final Reference2ObjectMap<DataComponentType<?>, Object> map = new Reference2ObjectArrayMap();
        private static transient /* synthetic */ String WmhfwuEtUS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        Builder() {
        }

        public <T> Builder set(DataComponentType<T> component, @Nullable T value) {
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

        public Builder addAll(DataComponentMap components) {
            for (TypedDataComponent<?> typedDataComponent : components) {
                this.map.put(typedDataComponent.type(), typedDataComponent.value());
            }
            return this;
        }

        public DataComponentMap build() {
            return Builder.buildFromMapTrusted(this.map);
        }

        private static DataComponentMap buildFromMapTrusted(Map<DataComponentType<?>, Object> map) {
            if (map.isEmpty()) {
                return EMPTY;
            }
            DataComponentType[] componentTypes = new DataComponentType[DataComponentModifeir.DATA_COMPONENTS];
            Object[] componentValues = new Object[DataComponentModifeir.DATA_COMPONENTS];
            IntArrayList liveIndices = new IntArrayList(map.size());
            for (Map.Entry<DataComponentType<?>, Object> entry : map.entrySet()) {
                DataComponentType<?> componentType = entry.getKey();
                int index = componentType.componentIndex();
                componentTypes[index] = componentType;
                componentValues[index] = entry.getValue();
                liveIndices.add(index);
            }
            return new SimpleMap(map.size() < 8 ? new Reference2ObjectArrayMap(map) : new Reference2ObjectOpenHashMap(map), componentTypes, componentValues, liveIndices);
        }

        record SimpleMap(Reference2ObjectMap<DataComponentType<?>, Object> map, DataComponentType[] componentTypes, Object[] componentValues, IntArrayList liveIndices) implements DataComponentMap
        {
            private static transient /* synthetic */ String gahcTsXIXC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
                int len = this.liveIndices.size();
                if (len == 0) {
                    return "{}";
                }
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append('{');
                boolean first = true;
                for (int itr = 0; itr < len; ++itr) {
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

            private final class KeySet
            extends AbstractSet<DataComponentType<?>> {
                private static transient /* synthetic */ String cqLauPfeHQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                private KeySet() {
                }

                @Override
                public Iterator<DataComponentType<?>> iterator() {
                    return new Iterator<DataComponentType<?>>(){
                        private int cursor = 0;
                        private int lastReturnedIndex = -1;
                        private static transient /* synthetic */ String cbQLujhcbG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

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
                            int removeAt = this.cursor - 1;
                            int last = SimpleMap.this.liveIndices.size() - 1;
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
                public boolean contains(Object o) {
                    if (!(o instanceof DataComponentType)) {
                        return false;
                    }
                    DataComponentType dataComponentType = (DataComponentType)o;
                    return SimpleMap.this.componentTypes[dataComponentType.componentIndex()] != null;
                }

                @Override
                public boolean remove(Object o) {
                    if (!(o instanceof DataComponentType)) {
                        return false;
                    }
                    DataComponentType dataComponentType = (DataComponentType)o;
                    int idx = dataComponentType.componentIndex();
                    if (SimpleMap.this.componentValues[idx] == null) {
                        return false;
                    }
                    SimpleMap.this.componentValues[idx] = null;
                    IntListIterator intListIterator = SimpleMap.this.liveIndices.iterator();
                    while (intListIterator.hasNext()) {
                        int liveIndex = (Integer)intListIterator.next();
                        if (liveIndex != idx) continue;
                        SimpleMap.this.liveIndices.removeInt(liveIndex);
                        return true;
                    }
                    return false;
                }
            }

            private final class Itr
            implements Iterator<TypedDataComponent<?>> {
                private int cursor = 0;
                private int lastReturnedIndex = -1;
                private static transient /* synthetic */ String qsKuXHKvky = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

                private Itr() {
                }

                @Override
                public boolean hasNext() {
                    return this.cursor < SimpleMap.this.liveIndices.size();
                }

                @Override
                public TypedDataComponent<?> next() {
                    this.lastReturnedIndex = SimpleMap.this.liveIndices.getInt(this.cursor++);
                    return TypedDataComponent.createUnchecked(SimpleMap.this.componentTypes[this.lastReturnedIndex], SimpleMap.this.componentValues[this.lastReturnedIndex]);
                }

                @Override
                public void remove() {
                    int densePos;
                    SimpleMap.this.componentTypes[this.lastReturnedIndex] = null;
                    SimpleMap.this.componentValues[this.lastReturnedIndex] = null;
                    int last = SimpleMap.this.liveIndices.size() - 1;
                    if ((densePos = --this.cursor) != last) {
                        SimpleMap.this.liveIndices.set(densePos, SimpleMap.this.liveIndices.getInt(last));
                    }
                    SimpleMap.this.liveIndices.removeInt(last);
                    this.lastReturnedIndex = -1;
                }
            }
        }
    }
}

