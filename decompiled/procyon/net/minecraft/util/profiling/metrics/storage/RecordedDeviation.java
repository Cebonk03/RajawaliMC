// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling.metrics.storage;

import net.minecraft.util.profiling.ProfileResults;
import java.time.Instant;

public final class RecordedDeviation
{
    public final Instant timestamp;
    public final int tick;
    public final ProfileResults profilerResultAtTick;
    
    public RecordedDeviation(final Instant timestamp, final int tick, final ProfileResults profilerResultAtTick) {
        this.timestamp = timestamp;
        this.tick = tick;
        this.profilerResultAtTick = profilerResultAtTick;
    }
}
