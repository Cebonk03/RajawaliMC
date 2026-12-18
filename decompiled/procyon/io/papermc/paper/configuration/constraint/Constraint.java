// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.constraint;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.lang.annotation.ElementType;
import java.lang.annotation.Target;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Retention;
import java.lang.annotation.Documented;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD, ElementType.TYPE, ElementType.PARAMETER })
public @interface Constraint {
    Class<? extends org.spongepowered.configurate.objectmapping.meta.Constraint<?>> value();
    
    public static class Factory implements org.spongepowered.configurate.objectmapping.meta.Constraint.Factory<Constraint, Object>
    {
        public org.spongepowered.configurate.objectmapping.meta.Constraint<Object> make(final Constraint data, final Type type) {
            try {
                final Constructor<? extends org.spongepowered.configurate.objectmapping.meta.Constraint<?>> constructor = data.value().getDeclaredConstructor((Class<?>[])new Class[0]);
                constructor.trySetAccessible();
                return (org.spongepowered.configurate.objectmapping.meta.Constraint<Object>)constructor.newInstance(new Object[0]);
            }
            catch (final ReflectiveOperationException e) {
                throw new RuntimeException("Could not create constraint", e);
            }
        }
    }
}
