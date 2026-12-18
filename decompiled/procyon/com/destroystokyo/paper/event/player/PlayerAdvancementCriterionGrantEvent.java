// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.advancement.AdvancementProgress;
import org.bukkit.advancement.Advancement;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerAdvancementCriterionGrantEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Advancement advancement;
    private final String criterion;
    private final AdvancementProgress advancementProgress;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerAdvancementCriterionGrantEvent(final Player player, final Advancement advancement, final String criterion) {
        super(player);
        this.advancement = advancement;
        this.criterion = criterion;
        this.advancementProgress = player.getAdvancementProgress(advancement);
    }
    
    public Advancement getAdvancement() {
        return this.advancement;
    }
    
    public String getCriterion() {
        return this.criterion;
    }
    
    public AdvancementProgress getAdvancementProgress() {
        return this.advancementProgress;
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
        return PlayerAdvancementCriterionGrantEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerAdvancementCriterionGrantEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
