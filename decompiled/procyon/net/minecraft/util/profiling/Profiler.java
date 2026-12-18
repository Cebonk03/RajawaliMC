// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import java.util.function.Supplier;
import java.util.concurrent.atomic.AtomicInteger;

public final class Profiler
{
    private static final ThreadLocal<TracyZoneFiller> TRACY_FILLER;
    private static final ThreadLocal<ProfilerFiller> ACTIVE;
    private static final AtomicInteger ACTIVE_COUNT;
    
    private Profiler() {
    }
    
    public static Scope use(final ProfilerFiller profiler) {
        startUsing(profiler);
        return Profiler::stopUsing;
    }
    
    private static void startUsing(final ProfilerFiller profiler) {
    }
    
    private static void stopUsing() {
    }
    
    private static ProfilerFiller decorateFiller(final ProfilerFiller filler) {
        return ProfilerFiller.combine(getDefaultFiller(), filler);
    }
    
    public static ProfilerFiller get() {
        return InactiveProfiler.INSTANCE;
    }
    
    private static ProfilerFiller getDefaultFiller() {
        return InactiveProfiler.INSTANCE;
    }
    
    static {
        TRACY_FILLER = ThreadLocal.withInitial((Supplier<? extends TracyZoneFiller>)TracyZoneFiller::new);
        ACTIVE = new ThreadLocal<ProfilerFiller>();
        ACTIVE_COUNT = new AtomicInteger();
    }
    
    public interface Scope extends AutoCloseable
    {
        void close();
    }
}
