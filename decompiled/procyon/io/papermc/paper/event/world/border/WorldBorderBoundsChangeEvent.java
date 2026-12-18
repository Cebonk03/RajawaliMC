// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.world.border;

import java.time.Duration;
import io.papermc.paper.util.Tick;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.WorldBorder;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;

@NullMarked
public class WorldBorderBoundsChangeEvent extends WorldBorderEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Type type;
    private final double oldSize;
    private double newSize;
    private long duration;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WorldBorderBoundsChangeEvent(final World world, final WorldBorder worldBorder, final Type type, final double oldSize, final double newSize, final long duration) {
        super(world, worldBorder);
        this.type = type;
        this.oldSize = oldSize;
        this.newSize = newSize;
        this.duration = duration;
    }
    
    public Type getType() {
        return this.type;
    }
    
    public double getOldSize() {
        return this.oldSize;
    }
    
    public double getNewSize() {
        return this.newSize;
    }
    
    public void setNewSize(final double newSize) {
        this.newSize = Math.clamp(newSize, 1.0, this.worldBorder.getMaxSize());
    }
    
    public long getDurationTicks() {
        return this.duration;
    }
    
    public void setDurationTicks(final long duration) {
        Preconditions.checkArgument(duration >= 0L && duration <= 2147483647L, "duration must be between 0-%s", Integer.MAX_VALUE);
        this.duration = duration;
        if (this.type == Type.INSTANT_MOVE) {
            this.type = Type.STARTED_MOVE;
        }
    }
    
    @Deprecated(forRemoval = true, since = "1.21.11")
    public long getDuration() {
        return Tick.of(this.getDurationTicks()).toMillis();
    }
    
    @Deprecated(forRemoval = true, since = "1.21.11")
    public void setDuration(final long duration) {
        this.setDurationTicks(Tick.tick().fromDuration(Duration.ofMillis(duration)));
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return WorldBorderBoundsChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WorldBorderBoundsChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Type
    {
        STARTED_MOVE, 
        INSTANT_MOVE;
    }
}
