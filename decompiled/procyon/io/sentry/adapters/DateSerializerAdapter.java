// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import io.sentry.SentryLevel;
import com.google.gson.JsonPrimitive;
import io.sentry.DateUtils;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import java.util.Date;
import com.google.gson.JsonSerializer;

@ApiStatus.Internal
public final class DateSerializerAdapter implements JsonSerializer<Date>
{
    @NotNull
    private final SentryOptions options;
    
    public DateSerializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public JsonElement serialize(@Nullable final Date src, @NotNull final Type typeOfSrc, @NotNull final JsonSerializationContext context) {
        try {
            return (src == null) ? null : new JsonPrimitive(DateUtils.getTimestamp(src));
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when serializing Date", e);
            return null;
        }
    }
}
