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

@Deprecated(forRemoval = true)
public class PlayerSpawnChangeEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Cause cause;
    private Location newSpawn;
    private boolean forced;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerSpawnChangeEvent(@NotNull final Player player, @Nullable final Location newSpawn, final boolean forced, @NotNull final Cause cause) {
        super(player);
        this.newSpawn = newSpawn;
        this.cause = cause;
        this.forced = forced;
    }
    
    @Nullable
    public Location getNewSpawn() {
        return this.newSpawn;
    }
    
    public void setNewSpawn(@Nullable final Location newSpawn) {
        if (newSpawn != null) {
            Preconditions.checkArgument(newSpawn.getWorld() != null, (Object)"Spawn location must have a world set");
            this.newSpawn = newSpawn.clone();
        }
        else {
            this.newSpawn = null;
        }
    }
    
    @NotNull
    public Cause getCause() {
        return this.cause;
    }
    
    public boolean isForced() {
        return this.forced;
    }
    
    public void setForced(final boolean forced) {
        this.forced = forced;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerSpawnChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerSpawnChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        COMMAND, 
        BED, 
        RESPAWN_ANCHOR, 
        PLUGIN, 
        RESET, 
        UNKNOWN;
    }
}
