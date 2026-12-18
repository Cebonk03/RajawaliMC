// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type;

import java.util.function.Function;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.Type;
import java.util.Optional;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public final class DurationOrDisabled
{
    private static final String DISABLE_VALUE = "disabled";
    public static final DurationOrDisabled USE_DISABLED;
    public static final ScalarSerializer<DurationOrDisabled> SERIALIZER;
    private Optional<Duration> value;
    
    public DurationOrDisabled(final Optional<Duration> value) {
        this.value = value;
    }
    
    public Optional<Duration> value() {
        return this.value;
    }
    
    public void value(final Optional<Duration> value) {
        this.value = value;
    }
    
    public Duration or(final Duration fallback) {
        return this.value.orElse(fallback);
    }
    
    static {
        USE_DISABLED = new DurationOrDisabled(Optional.empty());
        SERIALIZER = new Serializer();
    }
    
    private static final class Serializer extends ScalarSerializer<DurationOrDisabled>
    {
        Serializer() {
            super((Class)DurationOrDisabled.class);
        }
        
        public DurationOrDisabled deserialize(final Type type, final Object obj) throws SerializationException {
            if (!(obj instanceof String)) {
                throw new SerializationException(String.valueOf(obj) + "(" + String.valueOf(type) + ") is not a duration or 'disabled'");
            }
            final String string = (String)obj;
            if ("disabled".equalsIgnoreCase(string)) {
                return DurationOrDisabled.USE_DISABLED;
            }
            return new DurationOrDisabled(Optional.of(Duration.SERIALIZER.deserialize((Object)string)));
        }
        
        protected Object serialize(final DurationOrDisabled item, final Predicate<Class<?>> typeSupported) {
            return item.value.map((Function<? super Duration, ? extends String>)Duration::value).orElse("disabled");
        }
    }
}
