// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;

public class SpawnChangeEvent extends WorldEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Location previousLocation;
    
    @ApiStatus.Internal
    public SpawnChangeEvent(@NotNull final World world, @NotNull final Location previousLocation) {
        super(world);
        this.previousLocation = previousLocation;
    }
    
    @NotNull
    public Location getPreviousLocation() {
        return this.previousLocation.clone();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return SpawnChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return SpawnChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
