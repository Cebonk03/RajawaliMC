// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state;

import java.util.ArrayList;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import com.mojang.datafixers.util.Pair;
import java.util.stream.Stream;
import java.util.Collections;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.Encoder;
import java.util.Map;
import java.util.function.Function;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.block.state.properties.Property;
import com.google.common.collect.ImmutableSortedMap;
import java.util.regex.Pattern;

public class StateDefinition<O, S extends StateHolder<O, S>>
{
    static final Pattern NAME_PATTERN;
    private final O owner;
    private final ImmutableSortedMap<String, Property<?>> propertiesByName;
    private final ImmutableList<S> states;
    
    protected StateDefinition(final Function<O, S> stateValueFunction, final O owner, final Factory<O, S> valueFunction, final Map<String, Property<?>> propertiesByName) {
        this.owner = owner;
        this.propertiesByName = ImmutableSortedMap.copyOf((Map<? extends String, ? extends Property<?>>)propertiesByName);
        final Supplier<S> supplier = (Supplier<S>)(() -> stateValueFunction.apply(owner));
        MapCodec<S> mapCodec = MapCodec.of(Encoder.empty(), (MapDecoder<S>)Decoder.unit((Supplier<A>)supplier));
        for (final Map.Entry<String, Property<?>> entry : this.propertiesByName.entrySet()) {
            mapCodec = appendPropertyCodec(mapCodec, supplier, entry.getKey(), entry.getValue());
        }
        final MapCodec<S> mapCodec2 = mapCodec;
        final Map<Map<Property<?>, Comparable<?>>, S> map = (Map<Map<Property<?>, Comparable<?>>, S>)Maps.newLinkedHashMap();
        final List<S> list = (List<S>)Lists.newArrayList();
        Stream<List<Pair<Property<?>, Comparable<?>>>> stream = Stream.of(Collections.emptyList());
        for (final Property<?> property : this.propertiesByName.values()) {
            stream = stream.flatMap(list1 -> property.getPossibleValues().stream().map(value -> {
                final List<Pair<Property<?>, Comparable<?>>> list2 = (List<Pair<Property<?>, Comparable<?>>>)Lists.newArrayList((Iterable<?>)list1);
                list2.add((Pair<Property<?>, Comparable<?>>)Pair.of(property, value));
                return list2;
            }));
        }
        stream.forEach(list1 -> {
            final Reference2ObjectArrayMap<Property<?>, Comparable<?>> map2 = new Reference2ObjectArrayMap<Property<?>, Comparable<?>>(list1.size());
            list1.iterator();
            final Iterator iterator4;
            while (iterator4.hasNext()) {
                final Pair<Property<?>, Comparable<?>> pair = iterator4.next();
                map2.put(pair.getFirst(), pair.getSecond());
            }
            final S stateHolder2 = valueFunction.create(owner, map2, mapCodec1);
            map.put(map2, stateHolder2);
            list.add(stateHolder2);
            return;
        });
        for (final S stateHolder : list) {
            ((StateHolder<O, S>)stateHolder).populateNeighbours(map);
        }
        this.states = ImmutableList.copyOf((Collection<? extends S>)list);
    }
    
    private static <S extends StateHolder<?, S>, T extends Comparable<T>> MapCodec<S> appendPropertyCodec(final MapCodec<S> propertyCodec, final Supplier<S> holderSupplier, final String value, final Property<T> property) {
        return Codec.mapPair(propertyCodec, property.valueCodec().fieldOf(value).orElseGet(elseValue -> {}, () -> property.value(holderSupplier.get()))).xmap(holder -> holder.getFirst().setValue((Property<Comparable>)property, holder.getSecond().value()), holder -> Pair.of(holder, property.value(holder)));
    }
    
    public ImmutableList<S> getPossibleStates() {
        return this.states;
    }
    
    public S any() {
        return this.states.get(0);
    }
    
    public O getOwner() {
        return this.owner;
    }
    
    public Collection<Property<?>> getProperties() {
        return this.propertiesByName.values();
    }
    
    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("block", (Object)this.owner).add("properties", (Object)this.propertiesByName.values().stream().map((Function<? super Object, ?>)Property::getName).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList())).toString();
    }
    
    public Property<?> getProperty(final String propertyName) {
        return this.propertiesByName.get(propertyName);
    }
    
    static {
        NAME_PATTERN = Pattern.compile("^[a-z0-9_]+$");
    }
    
    public static class Builder<O, S extends StateHolder<O, S>>
    {
        private final O owner;
        private final Map<String, Property<?>> properties;
        
        public Builder(final O owner) {
            this.properties = (Map<String, Property<?>>)Maps.newHashMap();
            this.owner = owner;
        }
        
        public Builder<O, S> add(final Property<?>... properties) {
            for (final Property<?> property : properties) {
                this.validateProperty(property);
                this.properties.put(property.getName(), property);
            }
            return this;
        }
        
        private <T extends Comparable<T>> void validateProperty(final Property<T> property) {
            final String name = property.getName();
            if (!StateDefinition.NAME_PATTERN.matcher(name).matches()) {
                throw new IllegalArgumentException(String.valueOf(this.owner) + " has invalidly named property: " + name);
            }
            final Collection<T> possibleValues = property.getPossibleValues();
            if (possibleValues.size() <= 1) {
                throw new IllegalArgumentException(String.valueOf(this.owner) + " attempted use property " + name + " with <= 1 possible values");
            }
            for (final T comparable : possibleValues) {
                final String name2 = property.getName(comparable);
                if (!StateDefinition.NAME_PATTERN.matcher(name2).matches()) {
                    throw new IllegalArgumentException(String.valueOf(this.owner) + " has property: " + name + " with invalidly named value: " + name2);
                }
            }
            if (this.properties.containsKey(name)) {
                throw new IllegalArgumentException(String.valueOf(this.owner) + " has duplicate property: " + name);
            }
        }
        
        public StateDefinition<O, S> create(final Function<O, S> stateValueFunction, final Factory<O, S> stateFunction) {
            return new StateDefinition<O, S>(stateValueFunction, this.owner, stateFunction, this.properties);
        }
    }
    
    public interface Factory<O, S>
    {
        S create(final O p0, final Reference2ObjectArrayMap<Property<?>, Comparable<?>> p1, final MapCodec<S> p2);
    }
}
