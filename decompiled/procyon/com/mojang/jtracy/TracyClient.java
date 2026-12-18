// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.jtracy;

import java.util.stream.Stream;
import java.util.function.Supplier;
import java.util.Optional;
import java.util.Set;
import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicInteger;

public class TracyClient
{
    private static boolean loaded;
    private static AtomicInteger lastGpuContextId;
    
    public static boolean isAvailable() {
        return TracyClient.loaded;
    }
    
    public static synchronized void load() throws UnsatisfiedLinkError {
        if (!TracyClient.loaded) {
            new Loader().load();
            TracyClient.loaded = true;
        }
    }
    
    public static void markFrame() {
        if (TracyClient.loaded) {
            TracyBindings.markFrame(0L);
        }
    }
    
    public static void frameImage(final ByteBuffer image, final int width, final int height, final int offset, final boolean flip) {
        if (TracyClient.loaded) {
            TracyBindings.frameImage(image, width, height, offset, flip);
        }
    }
    
    public static Zone beginZone(final String name, final boolean captureSource) {
        if (TracyClient.loaded) {
            String function = "";
            String file = "";
            int line = 0;
            if (captureSource) {
                final StackWalker walker = StackWalker.getInstance(Set.of(StackWalker.Option.RETAIN_CLASS_REFERENCE), 2);
                StackWalker.StackFrame frame = null;
                final Optional<StackWalker.StackFrame> result = walker.walk(s -> s.filter(frame -> frame.getDeclaringClass() != TracyClient.class).findFirst());
                if (result.isPresent()) {
                    frame = result.get();
                    function = frame.getMethodName();
                    file = frame.getFileName();
                    line = frame.getLineNumber();
                }
            }
            return new Zone(TracyBindings.beginZone(name, function, file, line));
        }
        return Zone.UNAVAILABLE;
    }
    
    public static Zone beginZone(final String name, final String function, final String file, final int line) {
        if (TracyClient.loaded) {
            return new Zone(TracyBindings.beginZone(name, function, file, line));
        }
        return Zone.UNAVAILABLE;
    }
    
    public static void setThreadName(final String name, final int group) {
        if (TracyClient.loaded) {
            TracyBindings.setThreadName(name, group);
        }
    }
    
    public static Plot createPlot(final String name) {
        if (TracyClient.loaded) {
            return new Plot(TracyBindings.leakName(name));
        }
        return Plot.UNAVAILABLE;
    }
    
    public static DiscontinuousFrame createDiscontinuousFrame(final String name) {
        if (TracyClient.loaded) {
            return new DiscontinuousFrame(TracyBindings.leakName(name));
        }
        return DiscontinuousFrame.UNAVAILABLE;
    }
    
    public static ContinuousFrame createContinuousFrame(final String name) {
        if (TracyClient.loaded) {
            return new ContinuousFrame(TracyBindings.leakName(name));
        }
        return ContinuousFrame.UNAVAILABLE;
    }
    
    public static MemoryPool createMemoryPool(final String name) {
        if (TracyClient.loaded) {
            return new MemoryPool(TracyBindings.leakName(name));
        }
        return MemoryPool.UNAVAILABLE;
    }
    
    public static void reportAppInfo(final String text) {
        if (TracyClient.loaded) {
            TracyBindings.appInfo(text);
        }
    }
    
    public static void message(final String text) {
        if (TracyClient.loaded) {
            TracyBindings.message(text);
        }
    }
    
    public static void message(final String text, final int color) {
        if (TracyClient.loaded) {
            TracyBindings.messageColored(text, color);
        }
    }
    
    public static void message(final Supplier<String> text) {
        if (TracyClient.loaded) {
            TracyBindings.message((String)text.get());
        }
    }
    
    public static void message(final Supplier<String> text, final int color) {
        if (TracyClient.loaded) {
            TracyBindings.messageColored((String)text.get(), color);
        }
    }
    
    public static GpuContext createGpuContext(final GpuApi api, final long gpuTimestamp, final float gpuPeriod) {
        if (!TracyClient.loaded) {
            return GpuContext.UNAVAILABLE;
        }
        final int id = TracyClient.lastGpuContextId.incrementAndGet();
        if (id == 255) {
            throw new UnsupportedOperationException("Too many GPU contexts were created");
        }
        TracyBindings.newGpuContext(id, gpuTimestamp, gpuPeriod, 0, api.getId());
        return new GpuContext(id);
    }
    
    static {
        TracyClient.loaded = false;
        TracyClient.lastGpuContextId = new AtomicInteger(0);
    }
}
