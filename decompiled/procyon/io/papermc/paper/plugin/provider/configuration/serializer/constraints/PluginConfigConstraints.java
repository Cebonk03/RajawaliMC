// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration.serializer.constraints;

import java.util.Locale;
import java.util.regex.Pattern;
import org.spongepowered.configurate.serialize.SerializationException;
import io.papermc.paper.plugin.util.NamespaceChecker;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import org.spongepowered.configurate.objectmapping.meta.Constraint;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.Documented;
import java.util.Set;

public final class PluginConfigConstraints
{
    public static final Set<String> RESERVED_KEYS;
    
    static {
        RESERVED_KEYS = Set.of("bukkit", "minecraft", "mojang", "spigot", "paper");
    }
    
    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ ElementType.FIELD })
    public @interface PluginNameSpace {
        public static final class Factory implements Constraint.Factory<PluginNameSpace, String>
        {
            public Constraint<String> make(final PluginNameSpace data, final Type type) {
                return (Constraint<String>)(value -> {
                    if (value != null && !NamespaceChecker.isValidNameSpace(value)) {
                        throw new SerializationException("provided class '%s' is in an invalid namespace.".formatted(value));
                    }
                });
            }
        }
    }
    
    @Documented
    @Retention(RetentionPolicy.RUNTIME)
    @Target({ ElementType.FIELD })
    public @interface PluginName {
        public static final class Factory implements Constraint.Factory<PluginName, String>
        {
            private static final Pattern VALID_NAME;
            
            public Constraint<String> make(final PluginName data, final Type type) {
                return (Constraint<String>)(value -> {
                    if (value != null) {
                        if (PluginConfigConstraints.RESERVED_KEYS.contains(value.toLowerCase(Locale.ROOT))) {
                            throw new SerializationException("Restricted name, cannot use '%s' as a plugin name.".formatted(data));
                        }
                        if (value.indexOf(32) != -1) {
                            throw new SerializationException("Restricted name, cannot use 0x20 (space character) in a plugin name.");
                        }
                        if (!Factory.VALID_NAME.matcher(value).matches()) {
                            throw new SerializationException("name '" + value + "' contains invalid characters.");
                        }
                    }
                });
            }
            
            static {
                VALID_NAME = Pattern.compile("^[A-Za-z\\d _.-]+$");
            }
        }
    }
}
