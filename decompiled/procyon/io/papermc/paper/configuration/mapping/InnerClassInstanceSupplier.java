// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.mapping;

import org.spongepowered.configurate.util.CheckedSupplier;
import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.util.Objects;
import java.lang.reflect.Modifier;
import io.papermc.paper.configuration.ConfigurationPart;
import io.leangen.geantyref.GenericTypeReflector;
import java.util.HashMap;
import java.util.Map;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.function.Supplier;
import java.lang.reflect.AnnotatedType;
import org.spongepowered.configurate.util.CheckedFunction;

final class InnerClassInstanceSupplier implements CheckedFunction<AnnotatedType, Supplier<Object>, SerializationException>
{
    private final Map<Class<?>, Object> instanceMap;
    private final Map<Class<?>, Object> initialOverrides;
    
    InnerClassInstanceSupplier(final Map<Class<?>, Object> initialOverrides) {
        this.instanceMap = new HashMap<Class<?>, Object>();
        this.initialOverrides = initialOverrides;
    }
    
    public Supplier<Object> apply(final AnnotatedType target) throws SerializationException {
        final Class<?> type = GenericTypeReflector.erase(target.getType());
        if (this.initialOverrides.containsKey(type)) {
            this.instanceMap.put(type, this.initialOverrides.get(type));
            return () -> this.initialOverrides.get(type);
        }
        if (ConfigurationPart.class.isAssignableFrom(type) && !this.instanceMap.containsKey(type)) {
            try {
                Constructor<?> constructor;
                CheckedSupplier<Object, ReflectiveOperationException> instanceSupplier;
                if (type.getEnclosingClass() != null && !Modifier.isStatic(type.getModifiers())) {
                    final Object instance = this.instanceMap.get(type.getEnclosingClass());
                    if (instance == null) {
                        throw new SerializationException("Cannot create a new instance of an inner class " + type.getName() + " without an instance of its enclosing class " + type.getEnclosingClass().getName());
                    }
                    constructor = type.getDeclaredConstructor(type.getEnclosingClass());
                    instanceSupplier = (CheckedSupplier<Object, ReflectiveOperationException>)(() -> constructor.newInstance(instance));
                }
                else {
                    final Constructor<?> declaredConstructor;
                    constructor = (declaredConstructor = type.getDeclaredConstructor((Class<?>[])new Class[0]));
                    Objects.requireNonNull(declaredConstructor);
                    instanceSupplier = (CheckedSupplier<Object, ReflectiveOperationException>)(() -> declaredConstructor.newInstance(new Object[0]));
                }
                constructor.setAccessible(true);
                final Object instance = instanceSupplier.get();
                this.instanceMap.put(type, instance);
                return () -> instance;
            }
            catch (final ReflectiveOperationException e) {
                throw new SerializationException((Type)ConfigurationPart.class, String.valueOf(target) + " must be a valid ConfigurationPart", (Throwable)e);
            }
        }
        throw new SerializationException(String.valueOf(target) + " must be a valid ConfigurationPart");
    }
    
    Map<Class<?>, Object> instanceMap() {
        return this.instanceMap;
    }
}
