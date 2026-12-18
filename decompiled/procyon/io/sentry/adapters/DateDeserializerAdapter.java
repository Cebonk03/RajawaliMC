// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import io.sentry.DateUtils;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import com.google.gson.JsonElement;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import java.util.Date;
import com.google.gson.JsonDeserializer;

@ApiStatus.Internal
public final class DateDeserializerAdapter implements JsonDeserializer<Date>
{
    @NotNull
    private final SentryOptions options;
    
    public DateDeserializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public Date deserialize(@Nullable final JsonElement json, @NotNull final Type typeOfT, @NotNull final JsonDeserializationContext context) throws JsonParseException {
        try {
            return (json == null) ? null : DateUtils.getDateTime(json.getAsString());
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.DEBUG, "Error when deserializing UTC timestamp format, it might be millis timestamp format.", e);
            try {
                return DateUtils.getDateTimeWithMillisPrecision(json.getAsString());
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing millis timestamp format.", e);
                return null;
            }
        }
    }
}
