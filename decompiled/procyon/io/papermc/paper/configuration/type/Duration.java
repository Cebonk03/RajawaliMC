// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type;

import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.SerializationException;
import java.lang.reflect.Type;
import java.util.Objects;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import java.util.regex.Pattern;

public final class Duration
{
    private static final Pattern SPACE;
    private static final Pattern NOT_NUMERIC;
    public static final ScalarSerializer<Duration> SERIALIZER;
    private final long seconds;
    private final String value;
    
    private Duration(final String value) {
        this.value = value;
        this.seconds = getSeconds(value);
    }
    
    public long seconds() {
        return this.seconds;
    }
    
    public long ticks() {
        return this.seconds * 20L;
    }
    
    public String value() {
        return this.value;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final Duration duration = (Duration)o;
        return this.seconds == duration.seconds && this.value.equals(duration.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.seconds, this.value);
    }
    
    @Override
    public String toString() {
        return "Duration{seconds=" + this.seconds + ", value='" + this.value + "'}";
    }
    
    public static Duration of(final String time) {
        return new Duration(time);
    }
    
    private static int getSeconds(String str) {
        str = Duration.SPACE.matcher(str).replaceAll("");
        final char unit = str.charAt(str.length() - 1);
        str = Duration.NOT_NUMERIC.matcher(str).replaceAll("");
        double num;
        try {
            num = Double.parseDouble(str);
        }
        catch (final Exception e) {
            num = 0.0;
        }
        switch (unit) {
            case 'd': {
                num *= 86400.0;
                break;
            }
            case 'h': {
                num *= 3600.0;
                break;
            }
            case 'm': {
                num *= 60.0;
                break;
            }
        }
        return (int)num;
    }
    
    static {
        SPACE = Pattern.compile(" ");
        NOT_NUMERIC = Pattern.compile("[^-\\d.]");
        SERIALIZER = new Serializer();
    }
    
    static final class Serializer extends ScalarSerializer<Duration>
    {
        private Serializer() {
            super((Class)Duration.class);
        }
        
        public Duration deserialize(final Type type, final Object obj) throws SerializationException {
            return new Duration(obj.toString());
        }
        
        protected Object serialize(final Duration item, final Predicate<Class<?>> typeSupported) {
            return item.value();
        }
    }
}
