// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerBedLeaveEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Block bed;
    private boolean setBedSpawn;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerBedLeaveEvent(@NotNull final Player player, @NotNull final Block bed, final boolean setBedSpawn) {
        super(player);
        this.bed = bed;
        this.setBedSpawn = setBedSpawn;
    }
    
    @NotNull
    public Block getBed() {
        return this.bed;
    }
    
    @Deprecated(forRemoval = true)
    public boolean shouldSetSpawnLocation() {
        return this.setBedSpawn;
    }
    
    @Deprecated(forRemoval = true)
    public void setSpawnLocation(final boolean setBedSpawn) {
        this.setBedSpawn = setBedSpawn;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancelled) {
        this.cancelled = cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerBedLeaveEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerBedLeaveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
