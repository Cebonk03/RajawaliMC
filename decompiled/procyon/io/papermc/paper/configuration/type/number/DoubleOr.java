// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type.number;

import com.google.common.base.Preconditions;
import java.util.function.Predicate;
import java.lang.reflect.AnnotatedType;
import java.util.function.DoublePredicate;
import java.util.function.Function;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import java.util.OptionalDouble;

public interface DoubleOr
{
    default double or(final double fallback) {
        return this.value().orElse(fallback);
    }
    
    OptionalDouble value();
    
    default double doubleValue() {
        return this.value().orElseThrow();
    }
    
    record Default(OptionalDouble value) implements DoubleOr {
        public static final Default USE_DEFAULT;
        private static final String DEFAULT_VALUE = "default";
        public static final ScalarSerializer<Default> SERIALIZER;
        
        static {
            USE_DEFAULT = new Default(OptionalDouble.empty());
            SERIALIZER = (ScalarSerializer)new Serializer((Class<DoubleOr>)Default.class, (Function<OptionalDouble, DoubleOr>)Default::new, "default", Default.USE_DEFAULT);
        }
    }
    
    record Disabled(OptionalDouble value) implements DoubleOr {
        public static final Disabled DISABLED;
        private static final String DISABLED_VALUE = "disabled";
        public static final ScalarSerializer<Disabled> SERIALIZER;
        
        public boolean test(final DoublePredicate predicate) {
            return this.value.isPresent() && predicate.test(this.value.getAsDouble());
        }
        
        public boolean enabled() {
            return this.value.isPresent();
        }
        
        static {
            DISABLED = new Disabled(OptionalDouble.empty());
            SERIALIZER = (ScalarSerializer)new Serializer((Class<DoubleOr>)Disabled.class, (Function<OptionalDouble, DoubleOr>)Disabled::new, "disabled", Disabled.DISABLED);
        }
    }
    
    public static final class Serializer<T extends DoubleOr> extends OptionalNumSerializer<T, OptionalDouble>
    {
        Serializer(final Class<T> classOfT, final Function<OptionalDouble, T> factory, final String emptySerializedValue, final T emptyValue) {
            super(classOfT, emptySerializedValue, emptyValue, OptionalDouble::empty, OptionalDouble::isEmpty, factory, Double.TYPE);
        }
        
        protected Object serialize(final AnnotatedType type, final T item, final Predicate<Class<?>> typeSupported) {
            final OptionalDouble value = item.value();
            if (value.isPresent()) {
                return value.getAsDouble();
            }
            return super.emptySerializedValue;
        }
        
        @Override
        protected OptionalDouble full(final String value) {
            return OptionalDouble.of(Double.parseDouble(value));
        }
        
        @Override
        protected OptionalDouble full(final Number num) {
            return OptionalDouble.of(num.doubleValue());
        }
        
        @Override
        protected boolean belowZero(final OptionalDouble value) {
            Preconditions.checkArgument(value.isPresent());
            return value.getAsDouble() < 0.0;
        }
    }
}
