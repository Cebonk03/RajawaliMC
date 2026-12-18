// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import io.sentry.SentryLevel;
import com.google.gson.JsonPrimitive;
import java.util.Locale;
import com.google.gson.JsonElement;
import com.google.gson.JsonSerializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.Device;
import com.google.gson.JsonSerializer;

@ApiStatus.Internal
public final class OrientationSerializerAdapter implements JsonSerializer<Device.DeviceOrientation>
{
    @NotNull
    private final SentryOptions options;
    
    public OrientationSerializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public JsonElement serialize(@Nullable final Device.DeviceOrientation src, @NotNull final Type typeOfSrc, @NotNull final JsonSerializationContext context) {
        try {
            return (src == null) ? null : new JsonPrimitive(src.name().toLowerCase(Locale.ROOT));
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when serializing DeviceOrientation", e);
            return null;
        }
    }
}
