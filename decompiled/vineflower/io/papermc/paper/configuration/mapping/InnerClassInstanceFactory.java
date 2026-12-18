package io.papermc.paper.configuration.mapping;

import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Supplier;
import org.spongepowered.configurate.objectmapping.FieldDiscoverer.MutableInstanceFactory;
import org.spongepowered.configurate.serialize.SerializationException;

final class InnerClassInstanceFactory implements MutableInstanceFactory<Map<Field, DeserializedFieldInfo<?>>> {
   private final InnerClassInstanceSupplier instanceSupplier;
   private final AnnotatedType targetType;

   InnerClassInstanceFactory(InnerClassInstanceSupplier instanceSupplier, AnnotatedType targetType) {
      this.instanceSupplier = instanceSupplier;
      this.targetType = targetType;
   }

   public Map<Field, DeserializedFieldInfo<?>> begin() {
      return new LinkedHashMap<>();
   }

   public void complete(Object instance, Map<Field, DeserializedFieldInfo<?>> intermediate) throws SerializationException {
      for (Entry<Field, DeserializedFieldInfo<?>> entry : intermediate.entrySet()) {
         boolean hasProcessor = entry.getValue().processor() != null;

         try {
            Object valueInField = entry.getKey().get(instance);
            if (entry.getValue().deserializedValue() instanceof InnerClassFieldDiscoverer.ImplicitProvider(Supplier<Object> provider)) {
               Object newFieldValue = provider.get();
               if (hasProcessor) {
                  newFieldValue = entry.getValue().runProcessor(valueInField, newFieldValue);
               }

               if (newFieldValue != null && valueInField == null) {
                  entry.getKey().set(instance, newFieldValue);
               }
            } else {
               Object newFieldValue = entry.getValue().deserializedValue();
               if (hasProcessor) {
                  newFieldValue = entry.getValue().runProcessor(valueInField, newFieldValue);
               }

               entry.getKey().set(instance, newFieldValue);
            }
         } catch (IllegalAccessException e) {
            throw new SerializationException(this.targetType.getType(), e);
         } catch (SerializationException ex) {
            ex.initType(entry.getValue().fieldType());
         }
      }
   }

   public Object complete(Map<Field, DeserializedFieldInfo<?>> intermediate) throws SerializationException {
      Object targetInstance = Objects.requireNonNull(
         this.instanceSupplier.instanceMap().get(GenericTypeReflector.erase(this.targetType.getType())),
         () -> this.targetType.getType() + " must already have an instance created"
      );
      this.complete(targetInstance, intermediate);
      return targetInstance;
   }

   @Override
   public boolean canCreateInstances() {
      return true;
   }
}
