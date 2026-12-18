// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Predicate;
import java.util.Optional;
import com.google.common.collect.ImmutableMap;
import java.util.Iterator;
import java.util.Collection;
import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.Map;
import java.util.List;
import ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess;
import net.minecraft.util.StringRepresentable;

public final class EnumProperty<T extends Enum<T> & StringRepresentable> extends Property<T> implements PropertyAccess<T>
{
    private final List<T> values;
    private final Map<String, T> names;
    private final int[] ordinalToIndex;
    private int[] idLookupTable;
    
    @Override
    public final int moonrise$getIdFor(final T value) {
        final Class<T> target = this.getValueClass();
        return (value.getClass() != target && ((Enum<Enum>)value).getDeclaringClass() != target) ? -1 : this.idLookupTable[value.ordinal()];
    }
    
    private void init() {
        final Collection<T> values = this.getPossibleValues();
        final Class<T> clazz = this.getValueClass();
        int id = 0;
        Arrays.fill(this.idLookupTable = new int[clazz.getEnumConstants().length], -1);
        final T[] byId = (T[])Array.newInstance(clazz, values.size());
        for (final T value : values) {
            final int valueId = id++;
            byId[this.idLookupTable[value.ordinal()] = valueId] = value;
        }
        this.moonrise$setById(byId);
    }
    
    private EnumProperty(final String name, final Class<T> clazz, final List<T> values) {
        super(name, clazz);
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Trying to make empty EnumProperty '" + name);
        }
        this.values = List.copyOf((Collection<? extends T>)values);
        final T[] enums = clazz.getEnumConstants();
        this.ordinalToIndex = new int[enums.length];
        for (final T _enum : enums) {
            this.ordinalToIndex[_enum.ordinal()] = values.indexOf(_enum);
        }
        final ImmutableMap.Builder<String, T> builder = ImmutableMap.builder();
        for (final T _enum2 : values) {
            final String serializedName = _enum2.getSerializedName();
            builder.put(serializedName, _enum2);
        }
        this.names = builder.buildOrThrow();
        this.init();
    }
    
    @Override
    public List<T> getPossibleValues() {
        return this.values;
    }
    
    @Override
    public Optional<T> getValue(final String value) {
        return Optional.ofNullable(this.names.get(value));
    }
    
    @Override
    public String getName(final T value) {
        return value.getSerializedName();
    }
    
    @Override
    public int getInternalIndex(final T value) {
        return this.ordinalToIndex[value.ordinal()];
    }
    
    public boolean equals_unused(final Object other) {
        if (this != other) {
            if (other instanceof EnumProperty) {
                final EnumProperty<?> enumProperty = (EnumProperty<?>)other;
                if (super.equals(other) && this.values.equals(enumProperty.values)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int generateHashCode() {
        final int i = super.generateHashCode();
        return 31 * i + this.values.hashCode();
    }
    
    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(final String name, final Class<T> clazz) {
        return create(name, clazz, type -> true);
    }
    
    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(final String name, final Class<T> clazz, final Predicate<T> filter) {
        return create(name, clazz, (List<T>)Arrays.stream((Enum[])clazz.getEnumConstants()).filter((Predicate<? super Enum>)filter).collect((Collector<? super Enum, ?, List<T>>)Collectors.toList()));
    }
    
    @SafeVarargs
    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(final String name, final Class<T> clazz, final T... values) {
        return create(name, clazz, (List<T>)List.of((T[])values));
    }
    
    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(final String name, final Class<T> clazz, final List<T> values) {
        return new EnumProperty<T>(name, clazz, values);
    }
}
