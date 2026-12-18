package io.sentry.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.protocol.Contexts;
import java.lang.reflect.Type;
import java.util.Map.Entry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class ContextsSerializerAdapter implements JsonSerializer<Contexts> {
   @NotNull
   private final SentryOptions options;

   public ContextsSerializerAdapter(@NotNull SentryOptions options) {
      this.options = options;
   }

   @Nullable
   public JsonElement serialize(@Nullable Contexts src, @NotNull Type typeOfSrc, @NotNull JsonSerializationContext context) {
      if (src == null) {
         return null;
      }

      JsonObject object = new JsonObject();

      for (Entry<String, Object> entry : src.entrySet()) {
         try {
            JsonElement element = context.serialize(entry.getValue(), Object.class);
            if (element != null) {
               object.add(entry.getKey(), element);
            }
         } catch (JsonParseException e) {
            this.options.getLogger().log(SentryLevel.ERROR, "%s context key isn't serializable.");
         }
      }

      return object;
   }
}
