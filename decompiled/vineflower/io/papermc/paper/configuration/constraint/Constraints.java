package io.papermc.paper.configuration.constraint;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Type;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.objectmapping.meta.Constraint;
import org.spongepowered.configurate.serialize.SerializationException;

public final class Constraints {
   private Constraints() {
   }

   @Documented
   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Max {
      int value();

      final class Factory implements Constraint.Factory<Constraints.Max, Number> {
         public org.spongepowered.configurate.objectmapping.meta.Constraint<Number> make(Constraints.Max data, Type type) {
            return value -> {
               if (value != null && value.intValue() > data.value()) {
                  throw new SerializationException(value + " is greater than the max " + data.value());
               }
            };
         }
      }
   }

   @Documented
   @Retention(RetentionPolicy.RUNTIME)
   @Target(ElementType.FIELD)
   public @interface Min {
      int value();

      final class Factory implements Constraint.Factory<Constraints.Min, Number> {
         public org.spongepowered.configurate.objectmapping.meta.Constraint<Number> make(Constraints.Min data, Type type) {
            return value -> {
               if (value != null && value.intValue() < data.value()) {
                  throw new SerializationException(value + " is less than the min " + data.value());
               }
            };
         }
      }
   }

   public static final class Positive implements org.spongepowered.configurate.objectmapping.meta.Constraint<Number> {
      public void validate(@Nullable Number value) throws SerializationException {
         if (value != null && value.doubleValue() <= 0.0) {
            throw new SerializationException(value + " should be positive");
         }
      }
   }
}
