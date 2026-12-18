// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Collection;
import ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util.ZeroCollidingReferenceStateTable;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Map;
import java.util.function.Function;
import ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccessStateHolder;

public abstract class StateHolder<O, S> implements PropertyAccessStateHolder
{
    public static final String NAME_TAG = "Name";
    public static final String PROPERTIES_TAG = "Properties";
    public static final Function<Map.Entry<Property<?>, Comparable<?>>, String> PROPERTY_ENTRY_TO_STRING_FUNCTION;
    public final O owner;
    private Reference2ObjectArrayMap<Property<?>, Comparable<?>> values;
    private Map<Property<?>, S[]> neighbours;
    protected final MapCodec<S> propertiesCodec;
    protected ZeroCollidingReferenceStateTable<O, S> optimisedTable;
    protected final long tableIndex;
    
    @Override
    public final long moonrise$getTableIndex() {
        return this.tableIndex;
    }
    
    protected StateHolder(final O owner, final Reference2ObjectArrayMap<Property<?>, Comparable<?>> values, final MapCodec<S> propertiesCodec) {
        this.owner = owner;
        this.values = values;
        this.propertiesCodec = propertiesCodec;
        this.optimisedTable = new ZeroCollidingReferenceStateTable<O, S>(this.values.keySet());
        this.tableIndex = this.optimisedTable.getIndex(this);
    }
    
    public <T extends Comparable<T>> S cycle(final Property<T> property) {
        return this.setValue(property, (Comparable)findNextInCollection((List<V>)property.getPossibleValues(), (V)this.getValue((Property<T>)property)));
    }
    
    protected static <T> T findNextInCollection(final List<T> possibleValues, final T currentValue) {
        final int i = possibleValues.indexOf(currentValue) + 1;
        return (i == possibleValues.size()) ? possibleValues.getFirst() : possibleValues.get(i);
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(this.owner);
        if (!this.getValues().isEmpty()) {
            stringBuilder.append('[');
            stringBuilder.append(this.getValues().entrySet().stream().map((Function<? super Object, ?>)StateHolder.PROPERTY_ENTRY_TO_STRING_FUNCTION).collect((Collector<? super Object, ?, String>)Collectors.joining(",")));
            stringBuilder.append(']');
        }
        return stringBuilder.toString();
    }
    
    @Override
    public final boolean equals(final Object other) {
        return super.equals(other);
    }
    
    @Override
    public int hashCode() {
        return super.hashCode();
    }
    
    public Collection<Property<?>> getProperties() {
        return this.optimisedTable.getProperties();
    }
    
    public boolean hasProperty(final Property<?> property) {
        return property != null && this.optimisedTable.hasProperty(property);
    }
    
    public <T extends Comparable<T>> T getValue(final Property<T> property) {
        final T ret = this.optimisedTable.get(this.tableIndex, property);
        if (ret != null) {
            return ret;
        }
        throw new IllegalArgumentException("Cannot get property " + String.valueOf(property) + " as it does not exist in " + String.valueOf(this.owner));
    }
    
    public <T extends Comparable<T>> Optional<T> getOptionalValue(final Property<T> property) {
        return Optional.ofNullable((T)this.getNullableValue((Property<T>)property));
    }
    
    public <T extends Comparable<T>> T getValueOrElse(final Property<T> property, final T defaultValue) {
        return Objects.requireNonNullElse((T)this.getNullableValue((Property<T>)property), defaultValue);
    }
    
    private <T extends Comparable<T>> T getNullableValue(final Property<T> property) {
        return (T)((property == null) ? null : this.optimisedTable.get(this.tableIndex, property));
    }
    
    public <T extends Comparable<T>, V extends T> S setValue(final Property<T> property, final V value) {
        final S ret = this.optimisedTable.set(this.tableIndex, property, value);
        if (ret != null) {
            return ret;
        }
        throw new IllegalArgumentException("Cannot set property " + String.valueOf(property) + " to " + String.valueOf(value) + " on " + String.valueOf(this.owner));
    }
    
    public <T extends Comparable<T>, V extends T> S trySetValue(final Property<T> property, final V value) {
        if (property == null) {
            return (S)this;
        }
        final S ret = this.optimisedTable.trySet(this.tableIndex, property, value, (S)this);
        if (ret != null) {
            return ret;
        }
        throw new IllegalArgumentException("Cannot set property " + String.valueOf(property) + " to " + String.valueOf(value) + " on " + String.valueOf(this.owner));
    }
    
    private <T extends Comparable<T>, V extends T> S setValueInternal(final Property<T> property, final V value, final Comparable<?> comparable) {
        if (comparable.equals(value)) {
            return (S)this;
        }
        final int internalIndex = property.getInternalIndex(value);
        if (internalIndex < 0) {
            throw new IllegalArgumentException("Cannot set property " + String.valueOf(property) + " to " + String.valueOf(value) + " on " + String.valueOf(this.owner) + ", it is not an allowed value");
        }
        return this.neighbours.get(property)[internalIndex];
    }
    
    public void populateNeighbours(final Map<Map<Property<?>, Comparable<?>>, S> possibleStateMap) {
        final Map<Map<Property<?>, Comparable<?>>, S> map = possibleStateMap;
        if (this.optimisedTable.isLoaded()) {
            return;
        }
        this.optimisedTable.loadInTable(map);
        for (final Map.Entry<Map<Property<?>, Comparable<?>>, S> entry : map.entrySet()) {
            final S value = entry.getValue();
            ((StateHolder)value).optimisedTable = this.optimisedTable;
        }
        for (final Map.Entry<Map<Property<?>, Comparable<?>>, S> entry : map.entrySet()) {
            final S value = entry.getValue();
            ((StateHolder)value).values = null;
        }
    }
    
    private Map<Property<?>, Comparable<?>> makeNeighbourValues(final Property<?> property, final Comparable<?> value) {
        final Map<Property<?>, Comparable<?>> map = new Reference2ObjectArrayMap<Property<?>, Comparable<?>>(this.values);
        map.put(property, value);
        return map;
    }
    
    public Map<Property<?>, Comparable<?>> getValues() {
        final ZeroCollidingReferenceStateTable<O, S> table = this.optimisedTable;
        return table.isLoaded() ? table.getMapView(this.tableIndex) : this.values;
    }
    
    protected static <O, S extends StateHolder<O, S>> Codec<S> codec(final Codec<O> ownerCodec, final Function<O, S> defaultStateGetter) {
        return ownerCodec.dispatch("Name", stateHolder -> stateHolder.owner, object -> {
            final S stateHolder2 = defaultStateGetter.apply(object);
            return ((StateHolder)stateHolder2).getValues().isEmpty() ? MapCodec.unit(stateHolder2) : ((StateHolder)stateHolder2).propertiesCodec.codec().lenientOptionalFieldOf("Properties").xmap(optional -> optional.orElse(stateHolder), (Function<? super S, ? extends Optional<S>>)Optional::of);
        });
    }
    
    static {
        PROPERTY_ENTRY_TO_STRING_FUNCTION = new Function<Map.Entry<Property<?>, Comparable<?>>, String>() {
            @Override
            public String apply(final Map.Entry<Property<?>, Comparable<?>> propertyEntry) {
                if (propertyEntry == null) {
                    return "<NULL>";
                }
                final Property<?> property = propertyEntry.getKey();
                return property.getName() + "=" + this.getName(property, propertyEntry.getValue());
            }
            
            private <T extends Comparable<T>> String getName(final Property<T> property, final Comparable<?> value) {
                return property.getName((T)value);
            }
        };
    }
}
