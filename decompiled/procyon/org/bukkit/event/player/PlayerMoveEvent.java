// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerMoveEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Location from;
    private Location to;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerMoveEvent(@NotNull final Player player, @NotNull final Location from, @Nullable final Location to) {
        super(player);
        this.from = from;
        this.to = to;
    }
    
    @NotNull
    public Location getFrom() {
        return this.from;
    }
    
    public void setFrom(@NotNull final Location from) {
        this.validateLocation(from);
        this.from = from.clone();
    }
    
    @NotNull
    public Location getTo() {
        return this.to;
    }
    
    public void setTo(@NotNull final Location to) {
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
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    private void validateLocation(@NotNull final Location loc) {
        Preconditions.checkArgument(loc != null, (Object)"Cannot use null location!");
        Preconditions.checkArgument(loc.getWorld() != null, (Object)"Cannot use null location with null world!");
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerMoveEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerMoveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
