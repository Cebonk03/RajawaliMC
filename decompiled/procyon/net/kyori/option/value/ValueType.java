// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option.value;

import java.util.Objects;

public interface ValueType<T>
{
    default ValueType<String> stringType() {
        return ValueTypeImpl.Types.STRING;
    }
    
    default ValueType<Boolean> booleanType() {
        return ValueTypeImpl.Types.BOOLEAN;
    }
    
    default ValueType<Integer> integerType() {
        return ValueTypeImpl.Types.INT;
    }
    
    default ValueType<Double> doubleType() {
        return ValueTypeImpl.Types.DOUBLE;
    }
    
    default <E extends Enum<E>> ValueType<E> enumType(final Class<E> enumClazz) {
        return new ValueTypeImpl.EnumType<E>(Objects.requireNonNull(enumClazz, "enumClazz"));
    }
    
    Class<T> type();
    
    T parse(final String plainValue) throws IllegalArgumentException;
}
