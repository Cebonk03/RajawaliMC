// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.HandlerList;

public class WorldInitEvent extends WorldEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public WorldInitEvent(@NotNull final World world) {
        super(world);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return WorldInitEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return WorldInitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
