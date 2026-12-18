package io.sentry.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.SpanStatus;
import java.lang.reflect.Type;
import java.util.Locale;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class SpanStatusDeserializerAdapter implements JsonDeserializer<SpanStatus> {
   @NotNull
   private final SentryOptions options;

   public SpanStatusDeserializerAdapter(@NotNull SentryOptions options) {
      this.options = options;
   }

   @Nullable
   public SpanStatus deserialize(@Nullable JsonElement json, @NotNull Type typeOfT, @NotNull JsonDeserializationContext context) throws JsonParseException {
      try {
         return json == null ? null : SpanStatus.valueOf(json.getAsString().toUpperCase(Locale.ROOT));
      } catch (Exception e) {
         this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing SpanStatus", e);
         return null;
      }
   }
}
