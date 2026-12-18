/*
 * Decompiled with CFR 0.152.
 */
package io.sentry.adapters;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.SpanId;
import java.lang.reflect.Type;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class SpanIdSerializerAdapter
implements JsonSerializer<SpanId> {
    @NotNull
    private final SentryOptions options;
    private static transient /* synthetic */ String NcjFGiKETl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public SpanIdSerializerAdapter(@NotNull SentryOptions options) {
        this.options = options;
    }

    @Override
    @Nullable
    public JsonElement serialize(@Nullable SpanId src, @NotNull Type typeOfSrc, @NotNull JsonSerializationContext context) {
        try {
            return src == null ? null : new JsonPrimitive(src.toString());
        }
        catch (Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when serializing SpanId", e);
            return null;
        }
    }
}

