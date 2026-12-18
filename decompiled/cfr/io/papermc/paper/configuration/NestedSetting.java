/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedElement;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;

@Documented
@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.FIELD})
public @interface NestedSetting {
    public String[] value();

    public static class Factory
    implements NodeResolver.Factory {
        private static transient /* synthetic */ String FPVpUDvUlx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public @Nullable NodeResolver make(String name, AnnotatedElement element) {
            Object[] path;
            if (element.isAnnotationPresent(NestedSetting.class) && (path = element.getAnnotation(NestedSetting.class).value()).length > 0) {
                return node -> node.node(path);
            }
            return null;
        }
    }
}

