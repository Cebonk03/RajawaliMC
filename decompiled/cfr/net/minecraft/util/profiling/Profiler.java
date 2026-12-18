/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.profiling;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.TracyZoneFiller;
import org.jspecify.annotations.Nullable;

public final class Profiler {
    private static final ThreadLocal<TracyZoneFiller> TRACY_FILLER = ThreadLocal.withInitial(TracyZoneFiller::new);
    private static final ThreadLocal<@Nullable ProfilerFiller> ACTIVE = new ThreadLocal();
    private static final AtomicInteger ACTIVE_COUNT = new AtomicInteger();
    private static transient /* synthetic */ String drhCSKKLIT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Profiler() {
    }

    public static Scope use(ProfilerFiller profiler) {
        Profiler.startUsing(profiler);
        return Profiler::stopUsing;
    }

    private static void startUsing(ProfilerFiller profiler) {
    }

    private static void stopUsing() {
    }

    private static ProfilerFiller decorateFiller(ProfilerFiller filler) {
        return ProfilerFiller.combine(Profiler.getDefaultFiller(), filler);
    }

    public static ProfilerFiller get() {
        return InactiveProfiler.INSTANCE;
    }

    private static ProfilerFiller getDefaultFiller() {
        return InactiveProfiler.INSTANCE;
    }

    public static interface Scope
    extends AutoCloseable {
        @Override
        public void close();
    }
}

