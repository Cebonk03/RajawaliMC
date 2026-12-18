// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityMoveEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Location from;
    private Location to;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityMoveEvent(final LivingEntity entity, final Location from, final Location to) {
        super(entity);
        this.from = from;
        this.to = to;
    }
    
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)super.getEntity();
    }
    
    public Location getFrom() {
        return this.from;
    }
    
    public void setFrom(final Location from) {
        this.validateLocation(from);
        this.from = from.clone();
    }
    
    public Location getTo() {
        return this.to;
    }
    
    public void setTo(final Location to) {
        this.validateLocation(to);
        this.to = to.clone();
    }
    
    public boolean hasChangedPosition() {
        return this.hasExplicitlyChangedPosition() || !this.from.getWorld().equals(this.to.getWorld());
    }
    
    public boolean hasExplicitlyChangedPosition() {
        return this.from.getX() != this.to.getX() || this.from.getY() != this.to.getY() || this.from.getZ() != this.to.getZ();
    }
    
    public boolean hasChangedBlock() {
        return this.hasExplicitlyChangedBlock() || !this.from.getWorld().equals(this.to.getWorld());
    }
    
    public boolean hasExplicitlyChangedBlock() {
        return this.from.getBlockX() != this.to.getBlockX() || this.from.getBlockY() != this.to.getBlockY() || this.from.getBlockZ() != this.to.getBlockZ();
    }
    
    public boolean hasChangedOrientation() {
        return this.from.getPitch() != this.to.getPitch() || this.from.getYaw() != this.to.getYaw();
    }
    
    private void validateLocation(final Location loc) {
        Preconditions.checkArgument(loc != null, (Object)"Cannot use null location!");
        Preconditions.checkArgument(loc.getWorld() != null, (Object)"Cannot use null location with null world!");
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
        return EntityMoveEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityMoveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
