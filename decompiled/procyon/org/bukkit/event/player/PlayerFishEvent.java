// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerFishEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity entity;
    private final FishHook hookEntity;
    private final EquipmentSlot hand;
    private final State state;
    private int exp;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerFishEvent(@NotNull final Player player, @Nullable final Entity entity, @NotNull final FishHook hookEntity, @Nullable final EquipmentSlot hand, @NotNull final State state) {
        super(player);
        this.entity = entity;
        this.hookEntity = hookEntity;
        this.hand = hand;
        this.state = state;
    }
    
    @ApiStatus.Internal
    public PlayerFishEvent(@NotNull final Player player, @Nullable final Entity entity, @NotNull final FishHook hookEntity, @NotNull final State state) {
        this(player, entity, hookEntity, null, state);
    }
    
    @Nullable
    public Entity getCaught() {
        return this.entity;
    }
    
    @NotNull
    public FishHook getHook() {
        return this.hookEntity;
    }
    
    @Nullable
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    @NotNull
    public State getState() {
        return this.state;
    }
    
    public int getExpToDrop() {
        return this.exp;
    }
    
    public void setExpToDrop(final int amount) {
        this.exp = amount;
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
        return PlayerFishEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerFishEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum State
    {
        FISHING, 
        CAUGHT_FISH, 
        CAUGHT_ENTITY, 
        IN_GROUND, 
        FAILED_ATTEMPT, 
        REEL_IN, 
        BITE, 
        LURED;
    }
}
