/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.legacy;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import org.jspecify.annotations.Nullable;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;

@Documented
@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.FIELD})
public @interface RequiresSpigotInitialization {
    public Class<? extends NodeResolver> value();

    public static final class Factory
    implements NodeResolver.Factory {
        private final SpigotWorldConfig spigotWorldConfig;
        private final Table<Class<? extends NodeResolver>, String, NodeResolver> cache = HashBasedTable.create();
        private static transient /* synthetic */ String dVvXcvxVqR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Factory(SpigotWorldConfig spigotWorldConfig) {
            this.spigotWorldConfig = spigotWorldConfig;
        }

        @Override
        public @Nullable NodeResolver make(String name, AnnotatedElement element) {
            if (element.isAnnotationPresent(RequiresSpigotInitialization.class)) {
                return this.cache.row(element.getAnnotation(RequiresSpigotInitialization.class).value()).computeIfAbsent(name, key -> {
                    try {
                        Constructor<? extends NodeResolver> constructor = element.getAnnotation(RequiresSpigotInitialization.class).value().getDeclaredConstructor(String.class, SpigotWorldConfig.class);
                        constructor.trySetAccessible();
                        return constructor.newInstance(key, this.spigotWorldConfig);
                    }
                    catch (ReflectiveOperationException e) {
                        throw new RuntimeException("Could not create constraint", e);
                    }
                });
            }
            return null;
        }
    }
}

