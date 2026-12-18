// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import java.util.Iterator;
import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import java.util.Map;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.Contexts;
import com.google.gson.JsonSerializer;

@ApiStatus.Internal
public final class ContextsSerializerAdapter implements JsonSerializer<Contexts>
{
    @NotNull
    private final SentryOptions options;
    
    public ContextsSerializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public JsonElement serialize(@Nullable final Contexts src, @NotNull final Type typeOfSrc, @NotNull final JsonSerializationContext context) {
        if (src == null) {
            return null;
        }
        final JsonObject object = new JsonObject();
        for (final Map.Entry<String, Object> entry : src.entrySet()) {
            try {
                final JsonElement element = context.serialize(entry.getValue(), Object.class);
                if (element == null) {
                    continue;
                }
                object.add(entry.getKey(), element);
            }
            catch (final JsonParseException e) {
                this.options.getLogger().log(SentryLevel.ERROR, "%s context key isn't serializable.", new Object[0]);
            }
        }
        return object;
    }
}
