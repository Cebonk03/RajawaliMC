// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityLoadCrossbowEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack crossbow;
    private final EquipmentSlot hand;
    private boolean consumeItem;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityLoadCrossbowEvent(final LivingEntity entity, final ItemStack crossbow, final EquipmentSlot hand) {
        super(entity);
        this.consumeItem = true;
        this.crossbow = crossbow;
        this.hand = hand;
    }
    
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)super.getEntity();
    }
    
    public ItemStack getCrossbow() {
        return this.crossbow;
    }
    
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    public boolean shouldConsumeItem() {
        return this.consumeItem;
    }
    
    public void setConsumeItem(final boolean consume) {
        this.consumeItem = consume;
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
        return EntityLoadCrossbowEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityLoadCrossbowEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
