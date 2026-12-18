// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.world.border;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.WorldBorder;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;

@NullMarked
public class WorldBorderCenterChangeEvent extends WorldBorderEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Location oldCenter;
    private Location newCenter;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WorldBorderCenterChangeEvent(final World world, final WorldBorder worldBorder, final Location oldCenter, final Location newCenter) {
        super(world, worldBorder);
        this.oldCenter = oldCenter;
        this.newCenter = newCenter;
    }
    
    public Location getOldCenter() {
        return this.oldCenter.clone();
    }
    
    public Location getNewCenter() {
        return this.newCenter;
    }
    
    public void setNewCenter(final Location newCenter) {
        this.newCenter = newCenter.clone();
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
        return WorldBorderCenterChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WorldBorderCenterChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
