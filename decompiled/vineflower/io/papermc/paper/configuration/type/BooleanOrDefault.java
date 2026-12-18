package io.papermc.paper.configuration.type;

import java.lang.reflect.AnnotatedType;
import java.util.Locale;
import java.util.function.Predicate;
import org.apache.commons.lang3.BooleanUtils;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.serialize.ScalarSerializer;
import org.spongepowered.configurate.serialize.SerializationException;

public record BooleanOrDefault(@Nullable Boolean value) {
   public static final BooleanOrDefault USE_DEFAULT = new BooleanOrDefault(null);
   public static final ScalarSerializer<BooleanOrDefault> SERIALIZER = new BooleanOrDefault.Serializer();
   private static final String DEFAULT_VALUE = "default";

   public boolean or(boolean fallback) {
      return this.value == null ? fallback : this.value;
   }

   private static final class Serializer extends ScalarSerializer.Annotated<BooleanOrDefault> {
      Serializer() {
         super(BooleanOrDefault.class);
      }

      public BooleanOrDefault deserialize(AnnotatedType type, Object obj) throws SerializationException {
         if (obj instanceof String string) {
            if ("default".equalsIgnoreCase(string)) {
               return BooleanOrDefault.USE_DEFAULT;
            }

            try {
               return new BooleanOrDefault(BooleanUtils.toBoolean(string.toLowerCase(Locale.ROOT), "true", "false"));
            } catch (IllegalArgumentException ex) {
               throw new SerializationException(BooleanOrDefault.class, obj + "(" + type + ") is not a boolean or 'default'", ex);
            }
         } else if (obj instanceof Boolean bool) {
            return new BooleanOrDefault(bool);
         } else {
            throw new SerializationException(BooleanOrDefault.class, obj + "(" + type + ") is not a boolean or 'default'");
         }
      }

      protected Object serialize(AnnotatedType type, BooleanOrDefault item, Predicate<Class<?>> typeSupported) {
         Boolean value = item.value;
         return value != null ? value.toString() : "default";
      }
   }
}
