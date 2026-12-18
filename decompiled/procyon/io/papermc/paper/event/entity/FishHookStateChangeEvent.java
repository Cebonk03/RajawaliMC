// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FishHook;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public final class FishHookStateChangeEvent extends EntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final FishHook.HookState newHookState;
    
    @ApiStatus.Internal
    public FishHookStateChangeEvent(final FishHook entity, final FishHook.HookState newHookState) {
        super(entity);
        this.newHookState = newHookState;
    }
    
    public FishHook.HookState getNewHookState() {
        return this.newHookState;
    }
    
    @Override
    public FishHook getEntity() {
        return (FishHook)super.getEntity();
    }
    
    @Override
    public HandlerList getHandlers() {
        return FishHookStateChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return FishHookStateChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
