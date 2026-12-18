// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityBreedEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final LivingEntity mother;
    private final LivingEntity father;
    private final LivingEntity breeder;
    private final ItemStack bredWith;
    private int experience;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityBreedEvent(@NotNull final LivingEntity child, @NotNull final LivingEntity mother, @NotNull final LivingEntity father, @Nullable final LivingEntity breeder, @Nullable final ItemStack bredWith, final int experience) {
        super(child);
        this.mother = mother;
        this.father = father;
        this.breeder = breeder;
        this.bredWith = bredWith;
        this.experience = experience;
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    @NotNull
    public LivingEntity getMother() {
        return this.mother;
    }
    
    @NotNull
    public LivingEntity getFather() {
        return this.father;
    }
    
    @Nullable
    public LivingEntity getBreeder() {
        return this.breeder;
    }
    
    @Nullable
    public ItemStack getBredWith() {
        return this.bredWith;
    }
    
    public int getExperience() {
        return this.experience;
    }
    
    public void setExperience(final int experience) {
        Preconditions.checkArgument(experience >= 0, (Object)"Experience cannot be negative");
        this.experience = experience;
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
        return EntityBreedEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityBreedEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
