// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import com.google.gson.JsonParseException;
import java.util.Locale;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import com.google.gson.JsonElement;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.SentryLevel;
import com.google.gson.JsonDeserializer;

@ApiStatus.Internal
public final class SentryLevelDeserializerAdapter implements JsonDeserializer<SentryLevel>
{
    @NotNull
    private final SentryOptions options;
    
    public SentryLevelDeserializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public SentryLevel deserialize(@Nullable final JsonElement json, @NotNull final Type typeOfT, @NotNull final JsonDeserializationContext context) throws JsonParseException {
        try {
            return (json == null) ? null : SentryLevel.valueOf(json.getAsString().toUpperCase(Locale.ROOT));
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing SentryLevel", e);
            return null;
        }
    }
}
