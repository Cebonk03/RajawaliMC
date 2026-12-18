package io.papermc.paper.configuration.type.number;

import com.google.common.base.Preconditions;
import com.mojang.logging.LogUtils;
import java.lang.reflect.AnnotatedType;
import java.util.OptionalInt;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import org.slf4j.Logger;
import org.spongepowered.configurate.serialize.ScalarSerializer;

public interface IntOr {
   Logger LOGGER = LogUtils.getClassLogger();

   default int or(int fallback) {
      return this.value().orElse(fallback);
   }

   OptionalInt value();

   default boolean isDefined() {
      return this.value().isPresent();
   }

   default int intValue() {
      return this.value().orElseThrow();
   }

   record Default(OptionalInt value) implements IntOr {
      public static final IntOr.Default USE_DEFAULT = new IntOr.Default(OptionalInt.empty());
      private static final String DEFAULT_VALUE = "default";
      public static final ScalarSerializer<IntOr.Default> SERIALIZER = new IntOr.Serializer<>(IntOr.Default.class, IntOr.Default::new, "default", USE_DEFAULT);
   }

   record Disabled(OptionalInt value) implements IntOr {
      public static final IntOr.Disabled DISABLED = new IntOr.Disabled(OptionalInt.empty());
      private static final String DISABLED_VALUE = "disabled";
      public static final ScalarSerializer<IntOr.Disabled> SERIALIZER = new IntOr.Serializer<>(IntOr.Disabled.class, IntOr.Disabled::new, "disabled", DISABLED);

      public boolean test(IntPredicate predicate) {
         return this.value.isPresent() && predicate.test(this.value.getAsInt());
      }

      public boolean enabled() {
         return this.value.isPresent();
      }
   }

   final class Serializer<T extends IntOr> extends OptionalNumSerializer<T, OptionalInt> {
      private Serializer(Class<T> classOfT, Function<OptionalInt, T> factory, String emptySerializedValue, T emptyValue) {
         super(classOfT, emptySerializedValue, emptyValue, OptionalInt::empty, OptionalInt::isEmpty, factory, int.class);
      }

      protected OptionalInt full(String value) {
         return OptionalInt.of(Integer.parseInt(value));
      }

      protected OptionalInt full(Number num) {
         if (num.intValue() != num.doubleValue() || num.intValue() != num.longValue()) {
            IntOr.LOGGER.error("{} cannot be converted to an integer without losing information", num);
         }

         return OptionalInt.of(num.intValue());
      }

      protected boolean belowZero(OptionalInt value) {
         Preconditions.checkArgument(value.isPresent());
         return value.getAsInt() < 0;
      }

      protected Object serialize(AnnotatedType type, T item, Predicate<Class<?>> typeSupported) {
         OptionalInt value = item.value();
         return value.isPresent() ? value.getAsInt() : super.emptySerializedValue;
      }
   }
}
