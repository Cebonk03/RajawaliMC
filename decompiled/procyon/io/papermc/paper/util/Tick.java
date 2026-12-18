// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAmount;
import java.time.temporal.Temporal;
import java.util.Objects;
import java.time.Duration;
import org.jspecify.annotations.NullMarked;
import java.time.temporal.TemporalUnit;

@NullMarked
public final class Tick implements TemporalUnit
{
    private static final Tick INSTANCE;
    private final long milliseconds;
    
    public static Tick tick() {
        return Tick.INSTANCE;
    }
    
    private Tick(final long length) {
        this.milliseconds = length;
    }
    
    public static Duration of(final long ticks) {
        return Duration.of(ticks, Tick.INSTANCE);
    }
    
    public int fromDuration(final Duration duration) {
        Objects.requireNonNull(duration, "duration cannot be null");
        return Math.toIntExact(Math.floorDiv(duration.toMillis(), this.milliseconds));
    }
    
    @Override
    public Duration getDuration() {
        return Duration.ofMillis(this.milliseconds);
    }
    
    @Override
    public boolean isDurationEstimated() {
        return false;
    }
    
    @Override
    public boolean isDateBased() {
        return false;
    }
    
    @Override
    public boolean isTimeBased() {
        return true;
    }
    
    @Override
    public <R extends Temporal> R addTo(final R temporal, final long amount) {
        return (R)temporal.plus(this.getDuration().multipliedBy(amount));
    }
    
    @Override
    public long between(final Temporal start, final Temporal end) {
        return start.until(end, ChronoUnit.MILLIS) / this.milliseconds;
    }
    
    static {
        INSTANCE = new Tick(50L);
    }
}
