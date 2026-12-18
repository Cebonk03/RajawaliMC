// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import java.time.temporal.TemporalUnit;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.TimeUnit;
import java.time.Duration;
import io.papermc.paper.util.Tick;
import org.jetbrains.annotations.Nullable;

public interface WorldBorder
{
    @Nullable
    World getWorld();
    
    void reset();
    
    double getSize();
    
    void setSize(final double p0);
    
    void changeSize(final double p0, final long p1);
    
    @Deprecated(since = "1.21.11", forRemoval = true)
    default void setSize(final double newSize, final long seconds) {
        this.changeSize(Math.clamp(newSize, 1.0, this.getMaxSize()), Tick.tick().fromDuration(Duration.ofSeconds(seconds)));
    }
    
    @Deprecated(since = "1.21.11", forRemoval = true)
    default void setSize(final double newSize, @NotNull final TimeUnit unit, final long time) {
        Preconditions.checkArgument(unit != null, (Object)"TimeUnit cannot be null.");
        this.changeSize(newSize, Tick.tick().fromDuration(Duration.of(time, unit.toChronoUnit())));
    }
    
    @NotNull
    Location getCenter();
    
    void setCenter(final double p0, final double p1);
    
    void setCenter(@NotNull final Location p0);
    
    double getDamageBuffer();
    
    void setDamageBuffer(final double p0);
    
    double getDamageAmount();
    
    void setDamageAmount(final double p0);
    
    @Deprecated(since = "1.21.11", forRemoval = true)
    default int getWarningTime() {
        return (int)Tick.of(this.getWarningTimeTicks()).toSeconds();
    }
    
    @Deprecated(since = "1.21.11", forRemoval = true)
    default void setWarningTime(final int seconds) {
        Preconditions.checkArgument(seconds >= 0, (Object)"seconds cannot be lower than 0");
        this.setWarningTimeTicks(Tick.tick().fromDuration(Duration.ofSeconds(seconds)));
    }
    
    int getWarningTimeTicks();
    
    void setWarningTimeTicks(final int p0);
    
    int getWarningDistance();
    
    void setWarningDistance(final int p0);
    
    boolean isInside(@NotNull final Location p0);
    
    double getMaxSize();
    
    double getMaxCenterCoordinate();
}
