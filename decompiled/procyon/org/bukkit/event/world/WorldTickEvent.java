// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.HandlerList;

public class WorldTickEvent extends WorldEvent
{
    private static final HandlerList handlers;
    
    public WorldTickEvent(@NotNull final World world) {
        super(world);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return WorldTickEvent.handlers;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return WorldTickEvent.handlers;
    }
    
    static {
        handlers = new HandlerList();
    }
}
