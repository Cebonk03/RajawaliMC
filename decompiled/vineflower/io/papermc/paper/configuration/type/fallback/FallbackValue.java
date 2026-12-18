package io.papermc.paper.configuration.type.fallback;

import com.google.common.base.Preconditions;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.lang3.math.NumberUtils;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.serialize.SerializationException;

public abstract sealed class FallbackValue permits FallbackValue.Int {
   private static final String DEFAULT_VALUE = "default";
   static final FallbackValue.ContextKey<SpigotWorldConfig> SPIGOT_WORLD_CONFIG = new FallbackValue.ContextKey<>("SpigotWorldConfig");
   static final FallbackValue.ContextKey<Supplier<MinecraftServer>> MINECRAFT_SERVER = new FallbackValue.ContextKey<>("MinecraftServer");
   private final Map<FallbackValue.ContextKey<?>, Object> contextMap;

   protected FallbackValue(Map<FallbackValue.ContextKey<?>, Object> contextMap) {
      for (FallbackValue.ContextKey<?> contextKey : this.required()) {
         Preconditions.checkArgument(contextMap.containsKey(contextKey), contextMap + " is missing " + contextKey);
      }

      this.contextMap = contextMap;
   }

   protected abstract String serialize();

   protected abstract Set<FallbackValue.ContextKey<?>> required();

   protected <T> T get(FallbackValue.ContextKey<T> contextKey) {
      return Objects.requireNonNull((T)this.contextMap.get(contextKey), "Missing " + contextKey);
   }

   static class ContextKey<T> {
      private final String name;

      ContextKey(String name) {
         this.name = name;
      }

      @Override
      public String toString() {
         return this.name;
      }

      Map<FallbackValue.ContextKey<?>, Object> singleton(T value) {
         return Map.of(this, value);
      }
   }

   public abstract static non-sealed class Int extends FallbackValue {
      private final OptionalInt value;

      Int(Map<FallbackValue.ContextKey<?>, Object> contextMap, OptionalInt value) {
         super(contextMap);
         if (value.isEmpty()) {
            this.value = value;
         } else {
            this.value = this.process(value.getAsInt());
         }
      }

      public int value() {
         return this.value.orElseGet(this::fallback);
      }

      @Override
      protected final String serialize() {
         return this.value.isPresent() ? String.valueOf(this.value.getAsInt()) : "default";
      }

      protected OptionalInt process(int value) {
         return OptionalInt.of(value);
      }

      protected abstract int fallback();

      protected static OptionalInt fromObject(Object obj) throws SerializationException {
         if (obj instanceof OptionalInt optionalInt) {
            return optionalInt;
         } else {
            if (obj instanceof String string) {
               if ("default".equalsIgnoreCase(string)) {
                  return OptionalInt.empty();
               }

               if (NumberUtils.isParsable(string)) {
                  return OptionalInt.of(Integer.parseInt(string));
               }
            } else if (obj instanceof Integer num) {
               return OptionalInt.of(num);
            }

            throw new SerializationException(obj + " is not a integer or 'default'");
         }
      }
   }
}
