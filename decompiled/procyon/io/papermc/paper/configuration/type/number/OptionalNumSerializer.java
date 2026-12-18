// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type.number;

import java.lang.annotation.Annotation;
import org.spongepowered.configurate.serialize.SerializationException;
import org.apache.commons.lang3.math.NumberUtils;
import java.lang.reflect.AnnotatedType;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public abstract class OptionalNumSerializer<T, O> extends ScalarSerializer.Annotated<T>
{
    protected final String emptySerializedValue;
    protected final T emptyValue;
    private final Supplier<O> empty;
    private final Predicate<O> isEmpty;
    private final Function<O, T> factory;
    private final Class<?> number;
    
    protected OptionalNumSerializer(final Class<T> classOfT, final String emptySerializedValue, final T emptyValue, final Supplier<O> empty, final Predicate<O> isEmpty, final Function<O, T> factory, final Class<?> number) {
        super((Class)classOfT);
        this.emptySerializedValue = emptySerializedValue;
        this.emptyValue = emptyValue;
        this.empty = empty;
        this.isEmpty = isEmpty;
        this.factory = factory;
        this.number = number;
    }
    
    public final T deserialize(final AnnotatedType type, final Object obj) throws SerializationException {
        O value;
        if (obj instanceof final String string) {
            if (this.emptySerializedValue.equalsIgnoreCase(string)) {
                value = this.empty.get();
            }
            else {
                if (!NumberUtils.isParsable(string)) {
                    throw new SerializationException("%s (%s) is not a(n) %s or '%s'".formatted(obj, type, this.number.getSimpleName(), this.emptySerializedValue));
                }
                value = this.full(string);
            }
        }
        else {
            if (!(obj instanceof Number)) {
                throw new SerializationException("%s (%s) is not a(n) %s or '%s'".formatted(obj, type, this.number.getSimpleName(), this.emptySerializedValue));
            }
            final Number num = (Number)obj;
            value = this.full(num);
        }
        if (this.isEmpty.test(value) || (type.isAnnotationPresent(BelowZeroToEmpty.class) && this.belowZero(value))) {
            return this.emptyValue;
        }
        return this.factory.apply(value);
    }
    
    protected abstract O full(final String p0);
    
    protected abstract O full(final Number p0);
    
    protected abstract boolean belowZero(final O p0);
}
