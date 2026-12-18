package io.papermc.paper.configuration.mapping;

import io.leangen.geantyref.GenericTypeReflector;
import io.papermc.paper.configuration.ConfigurationPart;
import io.papermc.paper.configuration.WorldConfiguration;
import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SequencedMap;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer.FieldCollector;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer.InstanceFactory;
import org.spongepowered.configurate.serialize.SerializationException;

public final class InnerClassFieldDiscoverer implements FieldDiscoverer<Map<Field, DeserializedFieldInfo<?>>> {
   private final InnerClassInstanceSupplier instanceSupplier;
   private final FieldDiscoverer<Map<Field, Object>> delegate;
   private final Map<Class<? extends Annotation>, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>> fieldProcessors;

   private InnerClassFieldDiscoverer(
      InnerClassInstanceSupplier instanceSupplier,
      FieldDiscoverer<Map<Field, Object>> delegate,
      Map<Class<? extends Annotation>, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>> fieldProcessors
   ) {
      this.instanceSupplier = instanceSupplier;
      this.delegate = delegate;
      this.fieldProcessors = fieldProcessors;
   }

   @Override
   public <V> @Nullable FieldDiscoverer.FieldDiscoverer<Map<Field, DeserializedFieldInfo<?>>> discover(
      AnnotatedType target, FieldCollector<Map<Field, DeserializedFieldInfo<?>>, V> collector
   ) throws SerializationException {
      Class<?> clazz = GenericTypeReflector.erase(target.getType());
      if (ConfigurationPart.class.isAssignableFrom(clazz)) {
         Object dummyInstance = this.delegate.discover(target, (name, fieldType, container, deserializer, serializer) -> {
            if (!GenericTypeReflector.erase(fieldType.getType()).equals(clazz.getEnclosingClass())) {
               FieldProcessor<?> processor = null;

               label28:
               for (Annotation annotation : container.getAnnotations()) {
                  List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> definitions = this.fieldProcessors.get(annotation.annotationType());
                  if (definitions != null) {
                     for (Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>> def : definitions) {
                        if (GenericTypeReflector.isSuperType(def.type().getType(), GenericTypeReflector.box(fieldType.getType()))) {
                           processor = ((FieldProcessor.Factory<Annotation, ?>)def.factory()).make(annotation, fieldType);
                           break label28;
                        }
                     }
                  }
               }

               FieldProcessor<?> finalProcessor = processor;
               collector.accept(name, fieldType, container, (intermediate, newValue, implicitInitializer) -> {
                  SequencedMap<Field, Object> map = new LinkedHashMap<>();
                  deserializer.accept(map, newValue, implicitInitializer);
                  Object deserializedValue = Objects.requireNonNullElseGet(newValue, () -> new InnerClassFieldDiscoverer.ImplicitProvider(implicitInitializer));
                  intermediate.put(map.firstEntry().getKey(), new DeserializedFieldInfo<>(fieldType, deserializedValue, finalProcessor));
               }, serializer);
            }
         });
         return dummyInstance == null ? null : new InnerClassInstanceFactory(this.instanceSupplier, target);
      } else {
         return null;
      }
   }

   private static InnerClassFieldDiscoverer create(
      Map<Class<?>, Object> overrides, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> fieldProcessors
   ) {
      Map<Class<? extends Annotation>, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>>> processors = new LinkedHashMap<>();

      for (Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>> definition : fieldProcessors) {
         processors.computeIfAbsent((Class<? extends Annotation>)definition.annotation(), k -> new ArrayList<>()).add(definition);
      }

      InnerClassInstanceSupplier instanceSupplier = new InnerClassInstanceSupplier(overrides);
      return new InnerClassFieldDiscoverer(instanceSupplier, (FieldDiscoverer<Map<Field, Object>>)FieldDiscoverer.object(instanceSupplier), processors);
   }

   public static FieldDiscoverer<?> worldConfig(
      WorldConfiguration worldConfiguration, List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> fieldProcessors
   ) {
      Map<Class<?>, Object> overrides = Map.of(WorldConfiguration.class, worldConfiguration);
      return create(overrides, fieldProcessors);
   }

   public static FieldDiscoverer<?> globalConfig(List<Definition<?, ?, ? extends FieldProcessor.Factory<?, ?>>> fieldProcessors) {
      return create(Collections.emptyMap(), fieldProcessors);
   }

   record ImplicitProvider(Supplier<Object> provider) {
   }
}
