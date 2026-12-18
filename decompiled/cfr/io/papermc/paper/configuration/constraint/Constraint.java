/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.constraint;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import org.spongepowered.configurate.objectmapping.meta.Constraint;

@Documented
@Retention(value=RetentionPolicy.RUNTIME)
@Target(value={ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER})
public @interface Constraint {
    public Class<? extends org.spongepowered.configurate.objectmapping.meta.Constraint<?>> value();

    public static class Factory
    implements Constraint.Factory<Constraint, Object> {
        private static transient /* synthetic */ String YTVUOPFcHG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public org.spongepowered.configurate.objectmapping.meta.Constraint<Object> make(Constraint data, Type type) {
            try {
                Constructor<org.spongepowered.configurate.objectmapping.meta.Constraint<?>> constructor = data.value().getDeclaredConstructor(new Class[0]);
                constructor.trySetAccessible();
                return constructor.newInstance(new Object[0]);
            }
            catch (ReflectiveOperationException e) {
                throw new RuntimeException("Could not create constraint", e);
            }
        }
    }
}

