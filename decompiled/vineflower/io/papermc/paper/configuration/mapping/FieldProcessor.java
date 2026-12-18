package io.papermc.paper.configuration.mapping;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.serialize.SerializationException;

public interface FieldProcessor<V> {
   @Nullable V process(AnnotatedType var1, @Nullable V var2, @Nullable V var3) throws SerializationException;

   interface Factory<A extends Annotation, T> {
      FieldProcessor<T> make(A var1, AnnotatedType var2);
   }
}
