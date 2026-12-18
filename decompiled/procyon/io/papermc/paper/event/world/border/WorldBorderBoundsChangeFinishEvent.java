// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.world.border;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.WorldBorder;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class WorldBorderBoundsChangeFinishEvent extends WorldBorderEvent
{
    private static final HandlerList HANDLER_LIST;
    private final double oldSize;
    private final double newSize;
    private final double duration;
    
    @ApiStatus.Internal
    public WorldBorderBoundsChangeFinishEvent(final World world, final WorldBorder worldBorder, final double oldSize, final double newSize, final double duration) {
        super(world, worldBorder);
        this.oldSize = oldSize;
        this.newSize = newSize;
        this.duration = duration;
    }
    
    public double getOldSize() {
        return this.oldSize;
    }
    
    public double getNewSize() {
        return this.newSize;
    }
    
    public double getDuration() {
        return this.duration;
    }
    
    @Override
    public HandlerList getHandlers() {
        return WorldBorderBoundsChangeFinishEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WorldBorderBoundsChangeFinishEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
