/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.timings;

import co.aikar.timings.TimingHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public interface Timing
extends AutoCloseable {
    @NotNull
    public Timing startTiming();

    public void stopTiming();

    @NotNull
    public Timing startTimingIfSync();

    public void stopTimingIfSync();

    @Deprecated
    public void abort();

    @Nullable
    public TimingHandler getTimingHandler();

    @Override
    public void close();
}

