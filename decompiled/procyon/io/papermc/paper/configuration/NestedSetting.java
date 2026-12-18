// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration;

import org.spongepowered.configurate.ConfigurationNode;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.Documented;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD })
public @interface NestedSetting {
    String[] value();
    
    public static class Factory implements NodeResolver.Factory
    {
        public NodeResolver make(final String name, final AnnotatedElement element) {
            if (element.isAnnotationPresent(NestedSetting.class)) {
                final Object[] path = element.getAnnotation(NestedSetting.class).value();
                if (path.length > 0) {
                    return node -> node.node(path);
                }
            }
            return null;
        }
    }
}
