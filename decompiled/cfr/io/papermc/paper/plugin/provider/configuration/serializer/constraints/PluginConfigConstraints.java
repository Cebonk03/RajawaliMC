/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.plugin.provider.configuration.serializer.constraints;

import io.papermc.paper.plugin.util.NamespaceChecker;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import org.spongepowered.configurate.objectmapping.meta.Constraint;
import org.spongepowered.configurate.serialize.SerializationException;

public final class PluginConfigConstraints {
    public static final Set<String> RESERVED_KEYS = Set.of("bukkit", "minecraft", "mojang", "spigot", "paper");
    private static transient /* synthetic */ String BASPrKzzgw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Documented
    @Retention(value=RetentionPolicy.RUNTIME)
    @Target(value={ElementType.FIELD})
    public static @interface PluginNameSpace {

        public static final class Factory
        implements Constraint.Factory<PluginNameSpace, String> {
            private static transient /* synthetic */ String pMVeDQMwfc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public Constraint<String> make(PluginNameSpace data, Type type) {
                return value -> {
                    if (value != null && !NamespaceChecker.isValidNameSpace(value)) {
                        throw new SerializationException("provided class '%s' is in an invalid namespace.".formatted(value));
                    }
                };
            }
        }
    }

    @Documented
    @Retention(value=RetentionPolicy.RUNTIME)
    @Target(value={ElementType.FIELD})
    public static @interface PluginName {

        public static final class Factory
        implements Constraint.Factory<PluginName, String> {
            private static final Pattern VALID_NAME = Pattern.compile("^[A-Za-z\\d _.-]+$");
            private static transient /* synthetic */ String nBRiCKqrmB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public Constraint<String> make(PluginName data, Type type) {
                return value -> {
                    if (value != null) {
                        if (RESERVED_KEYS.contains(value.toLowerCase(Locale.ROOT))) {
                            throw new SerializationException("Restricted name, cannot use '%s' as a plugin name.".formatted(data));
                        }
                        if (value.indexOf(32) != -1) {
                            throw new SerializationException("Restricted name, cannot use 0x20 (space character) in a plugin name.");
                        }
                        if (!VALID_NAME.matcher((CharSequence)value).matches()) {
                            throw new SerializationException("name '" + value + "' contains invalid characters.");
                        }
                    }
                };
            }
        }
    }
}

