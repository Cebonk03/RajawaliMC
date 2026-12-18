package net.minecraft.util.context;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Map.Entry;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.Nullable;

public class ContextMap {
   private final Object[] params;

   ContextMap(Object[] params) {
      this.params = params;
   }

   ContextMap(Map<ContextKey<?>, Object> params) {
      this.params = new Object[ContextKey.CONTEXT_KEY_COUNTER];

      for (Entry<ContextKey<?>, Object> entry : params.entrySet()) {
         this.params[entry.getKey().id] = entry.getValue();
      }
   }

   public boolean has(ContextKey<?> key) {
      return this.params[key.id] != null;
   }

   public <T> T getOrThrow(ContextKey<T> key) {
      T object = (T)this.params[key.id];
      if (object == null) {
         throw new NoSuchElementException(key.name().toString());
      } else {
         return object;
      }
   }

   public <T> @Nullable T getOptional(ContextKey<T> key) {
      return (T)this.params[key.id];
   }

   @Contract("_,!null->!null; _,_->_")
   public <T> @Nullable T getOrDefault(ContextKey<T> key, @Nullable T defaultValue) {
      T value = (T)this.params[key.id];
      return value != null ? value : defaultValue;
   }

   public static class Builder {
      private final Object[] params = new Object[ContextKey.CONTEXT_KEY_COUNTER];

      public <T> ContextMap.Builder withParameter(ContextKey<T> key, T value) {
         this.params[key.id] = value;
         return this;
      }

      public <T> ContextMap.Builder withOptionalParameter(ContextKey<T> key, @Nullable T value) {
         this.params[key.id] = value;
         return this;
      }

      public <T> T getParameter(ContextKey<T> key) {
         T object = (T)this.params[key.id];
         if (object == null) {
            throw new NoSuchElementException(key.name().toString());
         } else {
            return object;
         }
      }

      public <T> @Nullable T getOptionalParameter(ContextKey<T> key) {
         return (T)this.params[key.id];
      }

      public ContextMap create(ContextKeySet contextKeySet) {
         return new ContextMap(this.params);
      }
   }
}
