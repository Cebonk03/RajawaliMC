// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.legacy;

import java.lang.reflect.Constructor;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.Documented;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD })
public @interface RequiresSpigotInitialization {
    Class<? extends NodeResolver> value();
    
    public static final class Factory implements NodeResolver.Factory
    {
        private final SpigotWorldConfig spigotWorldConfig;
        private final Table<Class<? extends NodeResolver>, String, NodeResolver> cache;
        
        public Factory(final SpigotWorldConfig spigotWorldConfig) {
            this.cache = (Table<Class<? extends NodeResolver>, String, NodeResolver>)HashBasedTable.create();
            this.spigotWorldConfig = spigotWorldConfig;
        }
        
        public NodeResolver make(final String name, final AnnotatedElement element) {
            if (element.isAnnotationPresent(RequiresSpigotInitialization.class)) {
                return this.cache.row(element.getAnnotation(RequiresSpigotInitialization.class).value()).computeIfAbsent(name, key -> {
                    try {
                        final Constructor<? extends NodeResolver> constructor = element.getAnnotation(RequiresSpigotInitialization.class).value().getDeclaredConstructor(String.class, SpigotWorldConfig.class);
                        constructor.trySetAccessible();
                        return (NodeResolver)constructor.newInstance(key, this.spigotWorldConfig);
                    }
                    catch (final ReflectiveOperationException e) {
                        throw new RuntimeException("Could not create constraint", e);
                    }
                });
            }
            return null;
        }
    }
}
