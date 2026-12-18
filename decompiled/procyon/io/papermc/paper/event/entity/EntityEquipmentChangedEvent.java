// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.Contract;
import org.bukkit.inventory.ItemStack;
import java.util.Collections;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlot;
import java.util.Map;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityEquipmentChangedEvent extends EntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Map<EquipmentSlot, EquipmentChange> equipmentChanges;
    
    @ApiStatus.Internal
    public EntityEquipmentChangedEvent(final LivingEntity entity, final Map<EquipmentSlot, EquipmentChange> equipmentChanges) {
        super(entity);
        this.equipmentChanges = equipmentChanges;
    }
    
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    public Map<EquipmentSlot, EquipmentChange> getEquipmentChanges() {
        return Collections.unmodifiableMap((Map<? extends EquipmentSlot, ? extends EquipmentChange>)this.equipmentChanges);
    }
    
    @Override
    public HandlerList getHandlers() {
        return EntityEquipmentChangedEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityEquipmentChangedEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    @ApiStatus.NonExtendable
    public interface EquipmentChange
    {
        @Contract(pure = true, value = "-> new")
        ItemStack oldItem();
        
        @Contract(pure = true, value = "-> new")
        ItemStack newItem();
    }
}
