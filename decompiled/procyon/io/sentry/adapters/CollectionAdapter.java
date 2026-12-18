// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import java.util.Iterator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import org.jetbrains.annotations.NotNull;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import java.util.Collection;
import com.google.gson.JsonSerializer;

@ApiStatus.Internal
public final class CollectionAdapter implements JsonSerializer<Collection<?>>
{
    @Nullable
    @Override
    public JsonElement serialize(@Nullable final Collection<?> src, @NotNull final Type typeOfSrc, @NotNull final JsonSerializationContext context) {
        if (src == null || src.isEmpty()) {
            return null;
        }
        final JsonArray array = new JsonArray();
        for (final Object child : src) {
            final JsonElement element = context.serialize(child);
            array.add(element);
        }
        return array;
    }
}
