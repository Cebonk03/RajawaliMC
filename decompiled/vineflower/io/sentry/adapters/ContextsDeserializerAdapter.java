package io.sentry.adapters;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.SpanContext;
import io.sentry.protocol.App;
import io.sentry.protocol.Browser;
import io.sentry.protocol.Contexts;
import io.sentry.protocol.Device;
import io.sentry.protocol.Gpu;
import io.sentry.protocol.OperatingSystem;
import io.sentry.protocol.SentryRuntime;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class ContextsDeserializerAdapter implements JsonDeserializer<Contexts> {
   @NotNull
   private final SentryOptions options;

   public ContextsDeserializerAdapter(@NotNull SentryOptions options) {
      this.options = options;
   }

   @Nullable
   public Contexts deserialize(@Nullable JsonElement json, @NotNull Type typeOfT, @NotNull JsonDeserializationContext context) throws JsonParseException {
      try {
         if (json != null && !json.isJsonNull()) {
            Contexts contexts = new Contexts();
            JsonObject jsonObject = json.getAsJsonObject();
            if (jsonObject != null && !jsonObject.isJsonNull()) {
               for (String key : jsonObject.keySet()) {
                  switch (key) {
                     case "app":
                        App app = this.parseObject(context, jsonObject, key, App.class);
                        if (app != null) {
                           contexts.setApp(app);
                        }
                        break;
                     case "browser":
                        Browser browser = this.parseObject(context, jsonObject, key, Browser.class);
                        if (browser != null) {
                           contexts.setBrowser(browser);
                        }
                        break;
                     case "device":
                        Device device = this.parseObject(context, jsonObject, key, Device.class);
                        if (device != null) {
                           contexts.setDevice(device);
                        }
                        break;
                     case "os":
                        OperatingSystem os = this.parseObject(context, jsonObject, key, OperatingSystem.class);
                        if (os != null) {
                           contexts.setOperatingSystem(os);
                        }
                        break;
                     case "runtime":
                        SentryRuntime runtime = this.parseObject(context, jsonObject, key, SentryRuntime.class);
                        if (runtime != null) {
                           contexts.setRuntime(runtime);
                        }
                        break;
                     case "gpu":
                        Gpu gpu = this.parseObject(context, jsonObject, key, Gpu.class);
                        if (gpu != null) {
                           contexts.setGpu(gpu);
                        }
                        break;
                     case "trace":
                        SpanContext trace = this.parseObject(context, jsonObject, key, SpanContext.class);
                        if (trace != null) {
                           contexts.setTrace(trace);
                        }
                        break;
                     default:
                        JsonElement element = jsonObject.get(key);
                        if (element != null && !element.isJsonNull()) {
                           try {
                              Object object = context.deserialize(element, Object.class);
                              contexts.put(key, object);
                           } catch (JsonParseException e) {
                              this.options.getLogger().log(SentryLevel.ERROR, e, "Error when deserializing the %s key.", key);
                           }
                        }
                  }
               }
            }

            return contexts;
         }
      } catch (Exception e) {
         this.options.getLogger().log(SentryLevel.ERROR, "Error when deserializing Contexts", e);
      }

      return null;
   }

   @Nullable
   private <T> T parseObject(@NotNull JsonDeserializationContext context, @NotNull JsonObject jsonObject, @NotNull String key, @NotNull Class<T> clazz) throws JsonParseException {
      JsonObject object = jsonObject.getAsJsonObject(key);
      return object != null && !object.isJsonNull() ? context.deserialize(object, clazz) : null;
   }
}
