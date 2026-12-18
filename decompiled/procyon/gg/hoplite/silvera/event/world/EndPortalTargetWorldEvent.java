// 
// Decompiled by Procyon v0.6.0
// 

package gg.hoplite.silvera.event.world;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.event.HandlerList;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.world.WorldEvent;

public class EndPortalTargetWorldEvent extends WorldEvent
{
    private final Entity entity;
    private World targetWorld;
    private static final HandlerList handlers;
    
    public EndPortalTargetWorldEvent(@NotNull final World worldContainingPortal, @Nullable final World targetWorld, @NotNull final Entity entity) {
        super(worldContainingPortal);
        this.entity = entity;
        this.targetWorld = targetWorld;
    }
    
    public void setTargetWorld(@NotNull final World targetWorld) {
        this.targetWorld = targetWorld;
    }
    
    @Nullable
    public World getTargetWorld() {
        return this.targetWorld;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EndPortalTargetWorldEvent.handlers;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EndPortalTargetWorldEvent.handlers;
    }
    
    static {
        handlers = new HandlerList();
    }
}
