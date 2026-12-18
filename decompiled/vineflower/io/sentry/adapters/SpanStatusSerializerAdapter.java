package io.sentry.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.SpanStatus;
import java.lang.reflect.Type;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class SpanStatusSerializerAdapter implements JsonSerializer<SpanStatus> {
   @NotNull
   private final SentryOptions options;

   public SpanStatusSerializerAdapter(@NotNull SentryOptions options) {
      this.options = options;
   }

   @Nullable
   public JsonElement serialize(@Nullable SpanStatus src, @NotNull Type typeOfSrc, @NotNull JsonSerializationContext context) {
      try {
         return src == null ? null : new JsonPrimitive(src.name().toLowerCase(Locale.ROOT));
      } catch (Exception e) {
         this.options.getLogger().log(SentryLevel.ERROR, "Error when serializing SpanStatus", e);
         return null;
      }
   }
}
