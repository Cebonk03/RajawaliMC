// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type.number;

import java.util.function.Predicate;
import java.lang.reflect.AnnotatedType;
import com.google.common.base.Preconditions;
import java.util.function.IntPredicate;
import java.util.function.Function;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import com.mojang.logging.LogUtils;
import java.util.OptionalInt;
import org.slf4j.Logger;

public interface IntOr
{
    public static final Logger LOGGER = LogUtils.getClassLogger();
    
    default int or(final int fallback) {
        return this.value().orElse(fallback);
    }
    
    OptionalInt value();
    
    default boolean isDefined() {
        return this.value().isPresent();
    }
    
    default int intValue() {
        return this.value().orElseThrow();
    }
    
    record Default(OptionalInt value) implements IntOr {
        public static final Default USE_DEFAULT;
        private static final String DEFAULT_VALUE = "default";
        public static final ScalarSerializer<Default> SERIALIZER;
        
        static {
            USE_DEFAULT = new Default(OptionalInt.empty());
            SERIALIZER = (ScalarSerializer)new Serializer((Class<IntOr>)Default.class, (Function<OptionalInt, IntOr>)Default::new, "default", Default.USE_DEFAULT);
        }
    }
    
    record Disabled(OptionalInt value) implements IntOr {
        public static final Disabled DISABLED;
        private static final String DISABLED_VALUE = "disabled";
        public static final ScalarSerializer<Disabled> SERIALIZER;
        
        public boolean test(final IntPredicate predicate) {
            return this.value.isPresent() && predicate.test(this.value.getAsInt());
        }
        
        public boolean enabled() {
            return this.value.isPresent();
        }
        
        static {
            DISABLED = new Disabled(OptionalInt.empty());
            SERIALIZER = (ScalarSerializer)new Serializer((Class<IntOr>)Disabled.class, (Function<OptionalInt, IntOr>)Disabled::new, "disabled", Disabled.DISABLED);
        }
    }
    
    public static final class Serializer<T extends IntOr> extends OptionalNumSerializer<T, OptionalInt>
    {
        private Serializer(final Class<T> classOfT, final Function<OptionalInt, T> factory, final String emptySerializedValue, final T emptyValue) {
            super(classOfT, emptySerializedValue, emptyValue, OptionalInt::empty, OptionalInt::isEmpty, factory, Integer.TYPE);
        }
        
        @Override
        protected OptionalInt full(final String value) {
            return OptionalInt.of(Integer.parseInt(value));
        }
        
        @Override
        protected OptionalInt full(final Number num) {
            if (num.intValue() != num.doubleValue() || num.intValue() != num.longValue()) {
                IntOr.LOGGER.error("{} cannot be converted to an integer without losing information", num);
            }
            return OptionalInt.of(num.intValue());
        }
        
        @Override
        protected boolean belowZero(final OptionalInt value) {
            Preconditions.checkArgument(value.isPresent());
            return value.getAsInt() < 0;
        }
        
        protected Object serialize(final AnnotatedType type, final T item, final Predicate<Class<?>> typeSupported) {
            final OptionalInt value = item.value();
            if (value.isPresent()) {
                return value.getAsInt();
            }
            return super.emptySerializedValue;
        }
    }
}
