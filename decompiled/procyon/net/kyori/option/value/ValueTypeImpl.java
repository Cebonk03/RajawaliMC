// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.option.value;

import java.util.Locale;
import java.util.HashMap;
import java.util.Map;

abstract class ValueTypeImpl<T> implements ValueType<T>
{
    private final Class<T> type;
    
    ValueTypeImpl(final Class<T> type) {
        this.type = type;
    }
    
    @Override
    public Class<T> type() {
        return this.type;
    }
    
    static IllegalArgumentException doNotKnowHowToTurn(final String input, final Class<?> expected, final String message) {
        throw new IllegalArgumentException("Do not know how to turn value '" + input + "' into a " + expected.getName() + ((message == null) ? "" : (": " + message)));
    }
    
    static final class Types
    {
        static ValueType<String> STRING;
        static ValueType<Boolean> BOOLEAN;
        static ValueType<Integer> INT;
        static ValueType<Double> DOUBLE;
        
        private Types() {
        }
        
        static {
            Types.STRING = new ValueTypeImpl<String>() {
                @Override
                public String parse(final String plainValue) throws IllegalArgumentException {
                    return plainValue;
                }
            };
            Types.BOOLEAN = new ValueTypeImpl<Boolean>() {
                @Override
                public Boolean parse(final String plainValue) throws IllegalArgumentException {
                    if (plainValue.equalsIgnoreCase("true")) {
                        return Boolean.TRUE;
                    }
                    if (plainValue.equalsIgnoreCase("false")) {
                        return Boolean.FALSE;
                    }
                    throw ValueTypeImpl.doNotKnowHowToTurn(plainValue, Boolean.class, null);
                }
            };
            Types.INT = new ValueTypeImpl<Integer>() {
                @Override
                public Integer parse(final String plainValue) throws IllegalArgumentException {
                    try {
                        return Integer.decode(plainValue);
                    }
                    catch (final NumberFormatException ex) {
                        throw ValueTypeImpl.doNotKnowHowToTurn(plainValue, Integer.class, ex.getMessage());
                    }
                }
            };
            Types.DOUBLE = new ValueTypeImpl<Double>() {
                @Override
                public Double parse(final String plainValue) throws IllegalArgumentException {
                    try {
                        return Double.parseDouble(plainValue);
                    }
                    catch (final NumberFormatException ex) {
                        throw ValueTypeImpl.doNotKnowHowToTurn(plainValue, Double.class, ex.getMessage());
                    }
                }
            };
        }
    }
    
    static final class EnumType<E extends Enum<E>> extends ValueTypeImpl<E>
    {
        private final Map<String, E> values;
        
        EnumType(final Class<E> type) {
            super(type);
            this.values = new HashMap<String, E>();
            for (final E entry : type.getEnumConstants()) {
                this.values.put(entry.name().toLowerCase(Locale.ROOT), entry);
            }
        }
        
        @Override
        public E parse(final String plainValue) throws IllegalArgumentException {
            final E result = this.values.get(plainValue.toLowerCase(Locale.ROOT));
            if (result == null) {
                throw ValueTypeImpl.doNotKnowHowToTurn(plainValue, this.type(), null);
            }
            return result;
        }
    }
}
