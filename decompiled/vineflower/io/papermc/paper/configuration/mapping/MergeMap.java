package io.papermc.paper.configuration.mapping;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.mojang.logging.LogUtils;
import io.papermc.paper.configuration.serializer.collection.map.MapSerializer;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedType;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;

@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MergeMap {
   Logger LOGGER = LogUtils.getClassLogger();
   Definition<MergeMap, Map<?, ?>, MergeMap.Factory> DEFINITION = new Definition<>(MergeMap.class, MapSerializer.TYPE, new MergeMap.Factory());

   boolean restricted() default true;

   final class Factory implements FieldProcessor.Factory<MergeMap, Map<?, ?>> {
      public FieldProcessor<Map<?, ?>> make(MergeMap data, AnnotatedType annotatedType) {
         return (target, deserializedValue, valueInField) -> {
            if (valueInField != null && deserializedValue != null) {
               if (data.restricted()) {
                  Set<?> invalidKeys = Sets.difference(deserializedValue.keySet(), valueInField.keySet()).immutableCopy();

                  for (Object invalidKey : invalidKeys) {
                     MergeMap.LOGGER.error("The key {} is not allowed to be added to the field {}", invalidKey, target);
                  }

                  deserializedValue.keySet().removeAll(invalidKeys);
               }

               valueInField.putAll(deserializedValue);
               return valueInField;
            } else {
               Preconditions.checkState(!data.restricted() || valueInField != null, "If marked as restricted, field must have a value");
               return deserializedValue;
            }
         };
      }
   }
}
