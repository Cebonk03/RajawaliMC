/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.util.profiling.metrics.storage;

import java.time.Instant;
import net.minecraft.util.profiling.ProfileResults;

public final class RecordedDeviation {
    public final Instant timestamp;
    public final int tick;
    public final ProfileResults profilerResultAtTick;
    private static transient /* synthetic */ String yEKLmBNwDj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public RecordedDeviation(Instant timestamp, int tick, ProfileResults profilerResultAtTick) {
        this.timestamp = timestamp;
        this.tick = tick;
        this.profilerResultAtTick = profilerResultAtTick;
    }
}

