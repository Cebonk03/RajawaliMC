/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.timings;

import co.aikar.timings.Timing;
import co.aikar.timings.TimingHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public final class NullTimingHandler
implements Timing {
    public static final Timing NULL = new NullTimingHandler();
    private static transient /* synthetic */ String oQZyANuzKZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @NotNull
    public Timing startTiming() {
        return this;
    }

    @Override
    public void stopTiming() {
    }

    @Override
    @NotNull
    public Timing startTimingIfSync() {
        return this;
    }

    @Override
    public void stopTimingIfSync() {
    }

    @Override
    public void abort() {
    }

    @Override
    @Nullable
    public TimingHandler getTimingHandler() {
        return null;
    }

    @Override
    public void close() {
    }
}

