// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityFertilizeEggEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final LivingEntity father;
    private final Player breeder;
    private final ItemStack bredWith;
    private int experience;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityFertilizeEggEvent(final LivingEntity mother, final LivingEntity father, final Player breeder, final ItemStack bredWith, final int experience) {
        super(mother);
        this.father = father;
        this.breeder = breeder;
        this.bredWith = bredWith;
        this.experience = experience;
    }
    
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)super.getEntity();
    }
    
    public LivingEntity getMother() {
        return this.getEntity();
    }
    
    public LivingEntity getFather() {
        return this.father;
    }
    
    public Player getBreeder() {
        return this.breeder;
    }
    
    public ItemStack getBredWith() {
        return this.bredWith;
    }
    
    public int getExperience() {
        return this.experience;
    }
    
    public void setExperience(final int experience) {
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
    
    @Override
    public HandlerList getHandlers() {
        return EntityFertilizeEggEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityFertilizeEggEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
