// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.Location;
import org.bukkit.GameEvent;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class GenericGameEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final GameEvent event;
    private final Location location;
    private final Entity entity;
    private int radius;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public GenericGameEvent(@NotNull final GameEvent event, @NotNull final Location location, @Nullable final Entity entity, final int radius, final boolean isAsync) {
        super(location.getWorld(), isAsync);
        this.event = event;
        this.location = location;
        this.entity = entity;
        this.radius = radius;
    }
    
    @NotNull
    public GameEvent getEvent() {
        return this.event;
    }
    
    @NotNull
    public Location getLocation() {
        return this.location.clone();
    }
    
    @Nullable
    public Entity getEntity() {
        return this.entity;
    }
    
    public int getRadius() {
        return this.radius;
    }
    
    public void setRadius(final int radius) {
        Preconditions.checkArgument(radius >= 0, (Object)"Radius must be >= 0");
        this.radius = radius;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return GenericGameEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return GenericGameEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
