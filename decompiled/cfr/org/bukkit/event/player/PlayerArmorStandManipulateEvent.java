/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class PlayerArmorStandManipulateEvent
extends PlayerInteractEntityEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final ItemStack playerItem;
    private final ItemStack armorStandItem;
    private final EquipmentSlot slot;
    private static transient /* synthetic */ String jTABNZaubD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerArmorStandManipulateEvent(@NotNull Player player, @NotNull ArmorStand clickedEntity, @NotNull ItemStack playerItem, @NotNull ItemStack armorStandItem, @NotNull EquipmentSlot slot, @NotNull EquipmentSlot hand) {
        super(player, clickedEntity, hand);
        this.playerItem = playerItem;
        this.armorStandItem = armorStandItem;
        this.slot = slot;
    }

    @Deprecated(since="1.19.2", forRemoval=true)
    public PlayerArmorStandManipulateEvent(@NotNull Player player, @NotNull ArmorStand clickedEntity, @NotNull ItemStack playerItem, @NotNull ItemStack armorStandItem, @NotNull EquipmentSlot slot) {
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

    @Override
    @NotNull
    public EquipmentSlot getHand() {
        return super.getHand();
    }

    @Override
    @NotNull
    public ArmorStand getRightClicked() {
        return (ArmorStand)this.clickedEntity;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

