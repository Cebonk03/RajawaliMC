/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import java.lang.reflect.Type;
import java.util.TimeZone;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class TimeZoneDeserializerAdapter
implements JsonDeserializer<TimeZone> {
    @NotNull
    private final SentryOptions options;
    private static transient /* synthetic */ String YvLRNYSXzG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TimeZoneDeserializerAdapter(@NotNull SentryOptions options) {
        this.options = options;
    }

    @Override
    @Nullable
    public TimeZone deserialize(@Nullable JsonElement json, @NotNull Type typeOfT, @NotNull JsonDeserializationContext context) throws JsonParseException {
        try {
            return json == null ? null : TimeZone.getTimeZone(json.getAsString());
        }
        catch (Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing TimeZone", e);
            return null;
        }
    }
}

