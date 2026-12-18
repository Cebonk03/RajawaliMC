// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.adapters;

import java.util.Iterator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import io.sentry.SpanContext;
import io.sentry.protocol.Gpu;
import io.sentry.protocol.SentryRuntime;
import io.sentry.protocol.OperatingSystem;
import io.sentry.protocol.Device;
import io.sentry.protocol.Browser;
import io.sentry.protocol.App;
import com.google.gson.JsonDeserializationContext;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;
import com.google.gson.JsonElement;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryOptions;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.Contexts;
import com.google.gson.JsonDeserializer;

@ApiStatus.Internal
public final class ContextsDeserializerAdapter implements JsonDeserializer<Contexts>
{
    @NotNull
    private final SentryOptions options;
    
    public ContextsDeserializerAdapter(@NotNull final SentryOptions options) {
        this.options = options;
    }
    
    @Nullable
    @Override
    public Contexts deserialize(@Nullable final JsonElement json, @NotNull final Type typeOfT, @NotNull final JsonDeserializationContext context) throws JsonParseException {
        try {
            if (json != null && !json.isJsonNull()) {
                final Contexts contexts = new Contexts();
                final JsonObject jsonObject = json.getAsJsonObject();
                if (jsonObject != null && !jsonObject.isJsonNull()) {
                    for (final String s : jsonObject.keySet()) {
                        final String key = s;
                        switch (s) {
                            case "app": {
                                final App app = this.parseObject(context, jsonObject, key, App.class);
                                if (app != null) {
                                    contexts.setApp(app);
                                    continue;
                                }
                                continue;
                            }
                            case "browser": {
                                final Browser browser = this.parseObject(context, jsonObject, key, Browser.class);
                                if (browser != null) {
                                    contexts.setBrowser(browser);
                                    continue;
                                }
                                continue;
                            }
                            case "device": {
                                final Device device = this.parseObject(context, jsonObject, key, Device.class);
                                if (device != null) {
                                    contexts.setDevice(device);
                                    continue;
                                }
                                continue;
                            }
                            case "os": {
                                final OperatingSystem os = this.parseObject(context, jsonObject, key, OperatingSystem.class);
                                if (os != null) {
                                    contexts.setOperatingSystem(os);
                                    continue;
                                }
                                continue;
                            }
                            case "runtime": {
                                final SentryRuntime runtime = this.parseObject(context, jsonObject, key, SentryRuntime.class);
                                if (runtime != null) {
                                    contexts.setRuntime(runtime);
                                    continue;
                                }
                                continue;
                            }
                            case "gpu": {
                                final Gpu gpu = this.parseObject(context, jsonObject, key, Gpu.class);
                                if (gpu != null) {
                                    contexts.setGpu(gpu);
                                    continue;
                                }
                                continue;
                            }
                            case "trace": {
                                final SpanContext trace = this.parseObject(context, jsonObject, key, SpanContext.class);
                                if (trace != null) {
                                    contexts.setTrace(trace);
                                    continue;
                                }
                                continue;
                            }
                            default: {
                                final JsonElement element = jsonObject.get(key);
                                if (element != null && !element.isJsonNull()) {
                                    try {
                                        final Object object = context.deserialize(element, Object.class);
                                        contexts.put(key, object);
                                    }
                                    catch (final JsonParseException e) {
                                        this.options.getLogger().log(SentryLevel.ERROR, e, "Error when deserializing the %s key.", key);
                                    }
                                    continue;
                                }
                                continue;
                            }
                        }
                    }
                }
                return contexts;
            }
        }
        catch (final Exception e2) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing Contexts", e2);
        }
        return null;
    }
    
    @Nullable
    private <T> T parseObject(@NotNull final JsonDeserializationContext context, @NotNull final JsonObject jsonObject, @NotNull final String key, @NotNull final Class<T> clazz) throws JsonParseException {
        final JsonObject object = jsonObject.getAsJsonObject(key);
        if (object != null && !object.isJsonNull()) {
            return context.deserialize(object, clazz);
        }
        return null;
    }
}
