// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.mapping;

import java.util.SequencedMap;
import java.util.Objects;
import java.util.function.Supplier;
import org.spongepowered.configurate.objectmapping.FieldData;
import java.lang.reflect.AnnotatedElement;
import java.util.Collections;
import io.papermc.paper.configuration.WorldConfiguration;
import java.util.Iterator;
import org.spongepowered.configurate.util.CheckedFunction;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import org.spongepowered.configurate.serialize.SerializationException;
import io.papermc.paper.configuration.ConfigurationPart;
import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.AnnotatedType;
import java.util.List;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.Map;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer;

public final class InnerClassFieldDiscoverer implements FieldDiscoverer<Map<Field, DeserializedFieldInfo<?>>>
{
    private final InnerClassInstanceSupplier instanceSupplier;
    private final FieldDiscoverer<Map<Field, Object>> delegate;
    private final Map<Class<? extends Annotation>, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>> fieldProcessors;
    
    private InnerClassFieldDiscoverer(final InnerClassInstanceSupplier instanceSupplier, final FieldDiscoverer<Map<Field, Object>> delegate, final Map<Class<? extends Annotation>, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>> fieldProcessors) {
        this.instanceSupplier = instanceSupplier;
        this.delegate = delegate;
        this.fieldProcessors = fieldProcessors;
    }
    
    public <V> FieldDiscoverer.InstanceFactory<Map<Field, DeserializedFieldInfo<?>>> discover(final AnnotatedType target, final FieldDiscoverer.FieldCollector<Map<Field, DeserializedFieldInfo<?>>, V> collector) throws SerializationException {
        final Class<?> clazz = GenericTypeReflector.erase(target.getType());
        if (!ConfigurationPart.class.isAssignableFrom(clazz)) {
            return null;
        }
        final Object dummyInstance = this.delegate.discover(target, (name, fieldType, container, deserializer, serializer) -> {
            if (!GenericTypeReflector.erase(fieldType.getType()).equals(clazz.getEnclosingClass())) {
                FieldProcessor<?> processor = null;
            Label_0166:
                for (final Annotation annotation : container.getAnnotations()) {
                    final List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> definitions = this.fieldProcessors.get(annotation.annotationType());
                    if (definitions != null) {
                        for (final Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>> def : definitions) {
                            if (GenericTypeReflector.isSuperType(def.type().getType(), GenericTypeReflector.box(fieldType.getType()))) {
                                processor = ((FieldProcessor.Factory)def.factory()).make(annotation, fieldType);
                                break Label_0166;
                            }
                        }
                    }
                }
                final FieldProcessor<?> finalProcessor = processor;
                collector.accept(name, fieldType, container, (intermediate, newValue, implicitInitializer) -> {
                    final SequencedMap<Field, Object> map = new LinkedHashMap<Field, Object>();
                    deserializer.accept((Object)map, newValue, implicitInitializer);
                    final Object deserializedValue = Objects.requireNonNullElseGet(newValue, () -> new ImplicitProvider(implicitInitializer));
                    intermediate.put(map.firstEntry().getKey(), new DeserializedFieldInfo(fieldType, deserializedValue, finalProcessor));
                }, serializer);
            }
        });
        if (dummyInstance == null) {
            return null;
        }
        return (FieldDiscoverer.InstanceFactory<Map<Field, DeserializedFieldInfo<?>>>)new InnerClassInstanceFactory(this.instanceSupplier, target);
    }
    
    private static InnerClassFieldDiscoverer create(final Map<Class<?>, Object> overrides, final List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> fieldProcessors) {
        final Map<Class<? extends Annotation>, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>> processors = new LinkedHashMap<Class<? extends Annotation>, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>>();
        for (final Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>> definition : fieldProcessors) {
            processors.computeIfAbsent((Class<? extends Annotation>)definition.annotation(), k -> new ArrayList()).add(definition);
        }
        final InnerClassInstanceSupplier instanceSupplier = new InnerClassInstanceSupplier(overrides);
        return new InnerClassFieldDiscoverer(instanceSupplier, (FieldDiscoverer<Map<Field, Object>>)FieldDiscoverer.object((CheckedFunction)instanceSupplier), processors);
    }
    
    public static FieldDiscoverer<?> worldConfig(final WorldConfiguration worldConfiguration, final List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> fieldProcessors) {
        final Map<Class<?>, Object> overrides = (Map<Class<?>, Object>)Map.of(WorldConfiguration.class, worldConfiguration);
        return (FieldDiscoverer<?>)create(overrides, fieldProcessors);
    }
    
    public static FieldDiscoverer<?> globalConfig(final List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> fieldProcessors) {
        return (FieldDiscoverer<?>)create(Collections.emptyMap(), fieldProcessors);
    }
    
    record ImplicitProvider(Supplier<Object> provider) {}
}
