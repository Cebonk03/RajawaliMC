// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import com.google.gson.JsonElement;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.SpanId;
import com.google.gson.JsonDeserializer;

@ApiStatus.Internal
public final class SpanIdDeserializerAdapter implements JsonDeserializer<SpanId>
{
    @NotNull
    private final SentryOptions options;
    
    public SpanIdDeserializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public SpanId deserialize(@Nullable final JsonElement json, @Nullable final Type typeOfT, @NotNull final JsonDeserializationContext context) throws JsonParseException {
        try {
            return (json == null) ? null : new SpanId(json.getAsString());
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing SpanId", e);
            return null;
        }
    }
}
