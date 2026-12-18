// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import java.util.Iterator;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import org.jetbrains.annotations.NotNull;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import java.util.Map;
import com.google.gson.JsonSerializer;

@ApiStatus.Internal
public final class MapAdapter implements JsonSerializer<Map<String, ?>>
{
    @Nullable
    @Override
    public JsonElement serialize(@Nullable final Map<String, ?> src, @NotNull final Type typeOfSrc, @NotNull final JsonSerializationContext context) {
        if (src == null || src.isEmpty()) {
            return null;
        }
        final JsonObject jsonObject = new JsonObject();
        for (final Map.Entry<String, ?> entry : src.entrySet()) {
            final JsonElement element = context.serialize(entry.getValue());
            jsonObject.add(entry.getKey(), element);
        }
        return jsonObject;
    }
}
