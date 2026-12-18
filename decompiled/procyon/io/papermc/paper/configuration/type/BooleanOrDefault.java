// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.type;

import java.util.function.Predicate;
import java.lang.reflect.Type;
import org.spongepowered.configurate.serialize.SerializationException;
import org.apache.commons.lang3.BooleanUtils;
import java.util.Locale;
import java.lang.reflect.AnnotatedType;
import org.spongepowered.configurate.serialize.ScalarSerializer;

record BooleanOrDefault(Boolean value) {
    public static final BooleanOrDefault USE_DEFAULT;
    public static final ScalarSerializer<BooleanOrDefault> SERIALIZER;
    private static final String DEFAULT_VALUE = "default";
    
    public boolean or(final boolean fallback) {
        return (this.value == null) ? fallback : this.value;
    }
    
    static {
        USE_DEFAULT = new BooleanOrDefault(null);
        SERIALIZER = (ScalarSerializer)new Serializer();
    }
    
    private static final class Serializer extends ScalarSerializer.Annotated<BooleanOrDefault>
    {
        Serializer() {
            super((Class)BooleanOrDefault.class);
        }
        
        public BooleanOrDefault deserialize(final AnnotatedType type, final Object obj) throws SerializationException {
            if (obj instanceof final String string) {
                if ("default".equalsIgnoreCase(string)) {
                    return BooleanOrDefault.USE_DEFAULT;
                }
                try {
                    return new BooleanOrDefault(BooleanUtils.toBoolean(string.toLowerCase(Locale.ROOT), "true", "false"));
                }
                catch (final IllegalArgumentException ex) {
                    throw new SerializationException((Type)BooleanOrDefault.class, String.valueOf(obj) + "(" + String.valueOf(type) + ") is not a boolean or 'default'", (Throwable)ex);
                }
            }
            if (obj instanceof final Boolean bool) {
                return new BooleanOrDefault(bool);
            }
            throw new SerializationException((Type)BooleanOrDefault.class, String.valueOf(obj) + "(" + String.valueOf(type) + ") is not a boolean or 'default'");
        }
        
        protected Object serialize(final AnnotatedType type, final BooleanOrDefault item, final Predicate<Class<?>> typeSupported) {
            final Boolean value = item.value;
            if (value != null) {
                return value.toString();
            }
            return "default";
        }
    }
}
