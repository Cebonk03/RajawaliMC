// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.configuration;

import org.spongepowered.configurate.ConfigurationNode;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;

@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD })
public @interface FlattenedResolver {
    public static final class Factory implements NodeResolver.Factory
    {
        public NodeResolver make(final String name, final AnnotatedElement element) {
            if (element.isAnnotationPresent(FlattenedResolver.class)) {
                return node -> node;
            }
            return null;
        }
    }
}
