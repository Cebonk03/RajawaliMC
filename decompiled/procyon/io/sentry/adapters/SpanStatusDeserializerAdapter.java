// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import java.util.Locale;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import com.google.gson.JsonElement;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.SpanStatus;
import com.google.gson.JsonDeserializer;

@ApiStatus.Internal
public final class SpanStatusDeserializerAdapter implements JsonDeserializer<SpanStatus>
{
    @NotNull
    private final SentryOptions options;
    
    public SpanStatusDeserializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public SpanStatus deserialize(@Nullable final JsonElement json, @NotNull final Type typeOfT, @NotNull final JsonDeserializationContext context) throws JsonParseException {
        try {
            return (json == null) ? null : SpanStatus.valueOf(json.getAsString().toUpperCase(Locale.ROOT));
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing SpanStatus", e);
            return null;
        }
    }
}
