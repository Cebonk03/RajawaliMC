package io.sentry.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Map.Entry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class MapAdapter implements JsonSerializer<Map<String, ?>> {
   @Nullable
   public JsonElement serialize(@Nullable Map<String, ?> src, @NotNull Type typeOfSrc, @NotNull JsonSerializationContext context) {
      if (src != null && !src.isEmpty()) {
         JsonObject jsonObject = new JsonObject();

         for (Entry<String, ?> entry : src.entrySet()) {
            JsonElement element = context.serialize(entry.getValue());
            jsonObject.add(entry.getKey(), element);
         }

         return jsonObject;
      } else {
         return null;
      }
   }
}
