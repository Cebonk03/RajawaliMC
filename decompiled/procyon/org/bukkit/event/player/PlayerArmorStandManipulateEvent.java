// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ArmorStand;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;

public class PlayerArmorStandManipulateEvent extends PlayerInteractEntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack playerItem;
    private final ItemStack armorStandItem;
    private final EquipmentSlot slot;
    
    @ApiStatus.Internal
    public PlayerArmorStandManipulateEvent(@NotNull final Player player, @NotNull final ArmorStand clickedEntity, @NotNull final ItemStack playerItem, @NotNull final ItemStack armorStandItem, @NotNull final EquipmentSlot slot, @NotNull final EquipmentSlot hand) {
        super(player, clickedEntity, hand);
        this.playerItem = playerItem;
        this.armorStandItem = armorStandItem;
        this.slot = slot;
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    public PlayerArmorStandManipulateEvent(@NotNull final Player player, @NotNull final ArmorStand clickedEntity, @NotNull final ItemStack playerItem, @NotNull final ItemStack armorStandItem, @NotNull final EquipmentSlot slot) {
        this(player, clickedEntity, playerItem, armorStandItem, slot, EquipmentSlot.HAND);
    }
    
    @NotNull
    public ItemStack getPlayerItem() {
        return this.playerItem;
    }
    
    @NotNull
    public ItemStack getArmorStandItem() {
        return this.armorStandItem;
    }
    
    @NotNull
    public EquipmentSlot getSlot() {
        return this.slot;
    }
    
    @NotNull
    @Override
    public EquipmentSlot getHand() {
        return super.getHand();
    }
    
    @NotNull
    @Override
    public ArmorStand getRightClicked() {
        return (ArmorStand)this.clickedEntity;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerArmorStandManipulateEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerArmorStandManipulateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
