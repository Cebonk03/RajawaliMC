package io.papermc.paper.configuration.type;

import java.lang.reflect.Type;
import java.util.Optional;
import java.util.function.Predicate;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

public final class DurationOrDisabled {
   private static final String DISABLE_VALUE = "disabled";
   public static final DurationOrDisabled USE_DISABLED = new DurationOrDisabled(Optional.empty());
   public static final ScalarSerializer<DurationOrDisabled> SERIALIZER = new DurationOrDisabled.Serializer();
   private Optional<Duration> value;

   public DurationOrDisabled(Optional<Duration> value) {
      this.value = value;
   }

   public Optional<Duration> value() {
      return this.value;
   }

   public void value(Optional<Duration> value) {
      this.value = value;
   }

   public Duration or(Duration fallback) {
      return this.value.orElse(fallback);
   }

   private static final class Serializer extends ScalarSerializer<DurationOrDisabled> {
      Serializer() {
         super(DurationOrDisabled.class);
      }

      public DurationOrDisabled deserialize(Type type, Object obj) throws SerializationException {
         if (obj instanceof String string) {
            return "disabled".equalsIgnoreCase(string)
               ? DurationOrDisabled.USE_DISABLED
               : new DurationOrDisabled(Optional.of(Duration.SERIALIZER.deserialize(string)));
         } else {
            throw new SerializationException(obj + "(" + type + ") is not a duration or 'disabled'");
         }
      }

      protected Object serialize(DurationOrDisabled item, Predicate<Class<?>> typeSupported) {
         return item.value.map(Duration::value).orElse("disabled");
      }
   }
}
