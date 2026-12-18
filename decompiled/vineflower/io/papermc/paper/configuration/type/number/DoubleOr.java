package io.papermc.paper.configuration.type.number;

import com.google.common.base.Preconditions;
import java.lang.reflect.AnnotatedType;
import java.util.OptionalDouble;
import java.util.function.DoublePredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public interface DoubleOr {
   default double or(double fallback) {
      return this.value().orElse(fallback);
   }

   OptionalDouble value();

   default double doubleValue() {
      return this.value().orElseThrow();
   }

   record Default(OptionalDouble value) implements DoubleOr {
      public static final DoubleOr.Default USE_DEFAULT = new DoubleOr.Default(OptionalDouble.empty());
      private static final String DEFAULT_VALUE = "default";
      public static final ScalarSerializer<DoubleOr.Default> SERIALIZER = new DoubleOr.Serializer<>(
         DoubleOr.Default.class, DoubleOr.Default::new, "default", USE_DEFAULT
      );
   }

   record Disabled(OptionalDouble value) implements DoubleOr {
      public static final DoubleOr.Disabled DISABLED = new DoubleOr.Disabled(OptionalDouble.empty());
      private static final String DISABLED_VALUE = "disabled";
      public static final ScalarSerializer<DoubleOr.Disabled> SERIALIZER = new DoubleOr.Serializer<>(
         DoubleOr.Disabled.class, DoubleOr.Disabled::new, "disabled", DISABLED
      );

      public boolean test(DoublePredicate predicate) {
         return this.value.isPresent() && predicate.test(this.value.getAsDouble());
      }

      public boolean enabled() {
         return this.value.isPresent();
      }
   }

   final class Serializer<T extends DoubleOr> extends OptionalNumSerializer<T, OptionalDouble> {
      Serializer(Class<T> classOfT, Function<OptionalDouble, T> factory, String emptySerializedValue, T emptyValue) {
         super(classOfT, emptySerializedValue, emptyValue, OptionalDouble::empty, OptionalDouble::isEmpty, factory, double.class);
      }

      protected Object serialize(AnnotatedType type, T item, Predicate<Class<?>> typeSupported) {
         OptionalDouble value = item.value();
         return value.isPresent() ? value.getAsDouble() : super.emptySerializedValue;
      }

      protected OptionalDouble full(String value) {
         return OptionalDouble.of(Double.parseDouble(value));
      }

      protected OptionalDouble full(Number num) {
         return OptionalDouble.of(num.doubleValue());
      }

      protected boolean belowZero(OptionalDouble value) {
         Preconditions.checkArgument(value.isPresent());
         return value.getAsDouble() < 0.0;
      }
   }
}
