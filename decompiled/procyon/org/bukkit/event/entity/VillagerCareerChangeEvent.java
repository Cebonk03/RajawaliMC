// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Villager;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class VillagerCareerChangeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Villager.Profession profession;
    private final ChangeReason reason;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public VillagerCareerChangeEvent(@NotNull final Villager villager, @NotNull final Villager.Profession profession, @NotNull final ChangeReason reason) {
        super(villager);
        this.profession = profession;
        this.reason = reason;
    }
    
    @NotNull
    @Override
    public Villager getEntity() {
        return (Villager)this.entity;
    }
    
    @NotNull
    public Villager.Profession getProfession() {
        return this.profession;
    }
    
    public void setProfession(@NotNull final Villager.Profession profession) {
        this.profession = profession;
    }
    
    @NotNull
    public ChangeReason getReason() {
        return this.reason;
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
        return VillagerCareerChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VillagerCareerChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum ChangeReason
    {
        LOSING_JOB, 
        EMPLOYED;
    }
}
