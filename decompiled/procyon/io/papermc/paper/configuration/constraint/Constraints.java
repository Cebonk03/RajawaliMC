// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.constraint;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.Documented;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.objectmapping.meta.Constraint;

public final class Constraints
{
    private Constraints() {
    }
    
    public static final class Positive implements Constraint<Number>
    {
        public void validate(final Number value) throws SerializationException {
            if (value != null && value.doubleValue() <= 0.0) {
                throw new SerializationException(String.valueOf(value) + " should be positive");
            }
        }
    }
    
    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ ElementType.FIELD })
    public @interface Max {
        int value();
        
        public static final class Factory implements Constraint.Factory<Max, Number>
        {
            public Constraint<Number> make(final Max data, final Type type) {
                return (Constraint<Number>)(value -> {
                    if (value != null && value.intValue() > data.value()) {
                        throw new SerializationException(String.valueOf(value) + " is greater than the max " + data.value());
                    }
                });
            }
        }
    }
    
    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ ElementType.FIELD })
    public @interface Min {
        int value();
        
        public static final class Factory implements Constraint.Factory<Min, Number>
        {
            public Constraint<Number> make(final Min data, final Type type) {
                return (Constraint<Number>)(value -> {
                    if (value != null && value.intValue() < data.value()) {
                        throw new SerializationException(String.valueOf(value) + " is less than the min " + data.value());
                    }
                });
            }
        }
    }
}
