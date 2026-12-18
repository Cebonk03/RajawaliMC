package io.sentry.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.protocol.SentryId;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class SentryIdDeserializerAdapter implements JsonDeserializer<SentryId> {
   @NotNull
   private final SentryOptions options;

   public SentryIdDeserializerAdapter(@NotNull SentryOptions options) {
      this.options = options;
   }

   @Nullable
   public SentryId deserialize(@Nullable JsonElement json, @NotNull Type typeOfT, @NotNull JsonDeserializationContext context) throws JsonParseException {
      try {
         return json == null ? null : new SentryId(json.getAsString());
      } catch (Exception e) {
         this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing SentryId", e);
         return null;
      }
   }
}
