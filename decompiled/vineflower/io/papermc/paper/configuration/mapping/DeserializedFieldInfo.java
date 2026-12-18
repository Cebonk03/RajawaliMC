package io.papermc.paper.configuration.mapping;

import com.google.common.base.Preconditions;
import java.lang.reflect.AnnotatedType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.serialize.SerializationException;

public record DeserializedFieldInfo<V>(AnnotatedType fieldType, Object deserializedValue, @Nullable FieldProcessor<V> processor) {
   public @Nullable V runProcessor(@Nullable Object valueInField, @Nullable Object deserializedValue) throws SerializationException {
      Preconditions.checkState(this.processor != null, "processor is null");
      return this.processor.process(this.fieldType, (V)deserializedValue, (V)valueInField);
   }
}
