// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import io.sentry.util.Objects;
import org.jetbrains.annotations.Nullable;
import java.util.Iterator;
import io.sentry.SpanContext;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.ConcurrentHashMap;

public final class Contexts extends ConcurrentHashMap<String, Object>
{
    private static final long serialVersionUID = 252445813254943011L;
    
    public Contexts() {
    }
    
    public Contexts(@NotNull final Contexts contexts) {
        for (final Map.Entry<String, Object> entry : contexts.entrySet()) {
            if (entry != null) {
                final Object value = entry.getValue();
                if ("app".equals(entry.getKey()) && value instanceof App) {
                    this.setApp(new App((App)value));
                }
                else if ("browser".equals(entry.getKey()) && value instanceof Browser) {
                    this.setBrowser(new Browser((Browser)value));
                }
                else if ("device".equals(entry.getKey()) && value instanceof Device) {
                    this.setDevice(new Device((Device)value));
                }
                else if ("os".equals(entry.getKey()) && value instanceof OperatingSystem) {
                    this.setOperatingSystem(new OperatingSystem((OperatingSystem)value));
                }
                else if ("runtime".equals(entry.getKey()) && value instanceof SentryRuntime) {
                    this.setRuntime(new SentryRuntime((SentryRuntime)value));
                }
                else if ("gpu".equals(entry.getKey()) && value instanceof Gpu) {
                    this.setGpu(new Gpu((Gpu)value));
                }
                else if ("trace".equals(entry.getKey()) && value instanceof SpanContext) {
                    this.setTrace(new SpanContext((SpanContext)value));
                }
                else {
                    this.put(entry.getKey(), value);
                }
            }
        }
    }
    
    @Nullable
    private <T> T toContextType(@NotNull final String key, @NotNull final Class<T> clazz) {
        final Object item = ((ConcurrentHashMap<K, Object>)this).get(key);
        return clazz.isInstance(item) ? clazz.cast(item) : null;
    }
    
    @Nullable
    public SpanContext getTrace() {
        return this.toContextType("trace", SpanContext.class);
    }
    
    public void setTrace(@Nullable final SpanContext traceContext) {
        Objects.requireNonNull(traceContext, "traceContext is required");
        ((ConcurrentHashMap<String, SpanContext>)this).put("trace", traceContext);
    }
    
    @Nullable
    public App getApp() {
        return this.toContextType("app", App.class);
    }
    
    public void setApp(@NotNull final App app) {
        ((ConcurrentHashMap<String, App>)this).put("app", app);
    }
    
    @Nullable
    public Browser getBrowser() {
        return this.toContextType("browser", Browser.class);
    }
    
    public void setBrowser(@NotNull final Browser browser) {
        ((ConcurrentHashMap<String, Browser>)this).put("browser", browser);
    }
    
    @Nullable
    public Device getDevice() {
        return this.toContextType("device", Device.class);
    }
    
    public void setDevice(@NotNull final Device device) {
        ((ConcurrentHashMap<String, Device>)this).put("device", device);
    }
    
    @Nullable
    public OperatingSystem getOperatingSystem() {
        return this.toContextType("os", OperatingSystem.class);
    }
    
    public void setOperatingSystem(@NotNull final OperatingSystem operatingSystem) {
        ((ConcurrentHashMap<String, OperatingSystem>)this).put("os", operatingSystem);
    }
    
    @Nullable
    public SentryRuntime getRuntime() {
        return this.toContextType("runtime", SentryRuntime.class);
    }
    
    public void setRuntime(@NotNull final SentryRuntime runtime) {
        ((ConcurrentHashMap<String, SentryRuntime>)this).put("runtime", runtime);
    }
    
    @Nullable
    public Gpu getGpu() {
        return this.toContextType("gpu", Gpu.class);
    }
    
    public void setGpu(@NotNull final Gpu gpu) {
        ((ConcurrentHashMap<String, Gpu>)this).put("gpu", gpu);
    }
}
