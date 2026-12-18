// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.state.properties;

import com.mojang.serialization.DynamicOps;
import com.google.common.base.MoreObjects;
import java.util.Optional;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.level.block.state.StateHolder;
import java.util.function.Function;
import com.mojang.serialization.DataResult;
import java.util.concurrent.atomic.AtomicInteger;
import com.mojang.serialization.Codec;
import ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.PropertyAccess;

public abstract class Property<T extends Comparable<T>> implements PropertyAccess<T>
{
    private final Class<T> clazz;
    private final String name;
    private Integer hashCode;
    private final Codec<T> codec;
    private final Codec<Value<T>> valueCodec;
    private static final AtomicInteger ID_GENERATOR;
    private final int id;
    private T[] byId;
    
    @Override
    public final int moonrise$getId() {
        return this.id;
    }
    
    @Override
    public final T moonrise$getById(final int id) {
        final T[] byId = this.byId;
        return (T)((id < 0 || id >= byId.length) ? null : this.byId[id]);
    }
    
    @Override
    public final void moonrise$setById(final T[] byId) {
        if (this.byId != null) {
            throw new IllegalStateException();
        }
        this.byId = byId;
    }
    
    @Override
    public abstract int moonrise$getIdFor(final T p0);
    
    protected Property(final String name, final Class<T> clazz) {
        this.codec = Codec.STRING.comapFlatMap(valueName -> this.getValue(valueName).map((Function<? super T, ? extends DataResult<?>>)DataResult::success).orElseGet(() -> DataResult.error(() -> "Unable to read property: " + String.valueOf(this) + " with value: " + valueName)), (Function<? super T, ?>)this::getName);
        this.valueCodec = this.codec.xmap((Function<? super T, ? extends Value<T>>)this::value, (Function<? super Value<T>, ? extends T>)Value::value);
        this.clazz = clazz;
        this.name = name;
        this.id = Property.ID_GENERATOR.getAndIncrement();
    }
    
    public Value<T> value(final T value) {
        return new Value<T>(this, value);
    }
    
    public Value<T> value(final StateHolder<?, ?> holder) {
        return new Value<T>(this, holder.getValue(this));
    }
    
    public Stream<Value<T>> getAllValues() {
        return this.getPossibleValues().stream().map((Function<? super Object, ? extends Value<T>>)this::value);
    }
    
    public Codec<T> codec() {
        return this.codec;
    }
    
    public Codec<Value<T>> valueCodec() {
        return this.valueCodec;
    }
    
    public String getName() {
        return this.name;
    }
    
    public Class<T> getValueClass() {
        return this.clazz;
    }
    
    public abstract List<T> getPossibleValues();
    
    public abstract String getName(final T p0);
    
    public abstract Optional<T> getValue(final String p0);
    
    public abstract int getInternalIndex(final T p0);
    
    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("name", (Object)this.name).add("clazz", (Object)this.clazz).add("values", (Object)this.getPossibleValues()).toString();
    }
    
    @Override
    public boolean equals(final Object other) {
        return this == other;
    }
    
    @Override
    public final int hashCode() {
        if (this.hashCode == null) {
            this.hashCode = this.generateHashCode();
        }
        return this.hashCode;
    }
    
    public int generateHashCode() {
        return 31 * this.clazz.hashCode() + this.name.hashCode();
    }
    
    public <U, S extends StateHolder<?, S>> DataResult<S> parseValue(final DynamicOps<U> ops, final S stateHolder, final U unparsedValue) {
        final DataResult<T> dataResult = this.codec.parse(ops, unparsedValue);
        return dataResult.map(parsedValue -> stateHolder.setValue(this, parsedValue)).setPartial(stateHolder);
    }
    
    static {
        ID_GENERATOR = new AtomicInteger();
    }
    
    record Value<T extends Comparable<T>>(Property<T> property, T value) {
        public Value {
            if (!property.getPossibleValues().contains(value)) {
                throw new IllegalArgumentException("Value " + String.valueOf(value) + " does not belong to property " + String.valueOf(property));
            }
        }
        
        @Override
        public String toString() {
            return this.property.getName() + "=" + this.property.getName(this.value);
        }
    }
}
