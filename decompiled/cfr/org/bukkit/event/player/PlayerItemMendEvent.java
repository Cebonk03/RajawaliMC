/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import java.util.function.IntUnaryOperator;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public class PlayerItemMendEvent
extends PlayerEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final ItemStack item;
    private final EquipmentSlot slot;
    private final ExperienceOrb experienceOrb;
    private final int consumedExperience;
    private int repairAmount;
    private boolean cancelled;
    private static transient /* synthetic */ String qPTrhyepOw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(forRemoval=true)
    @ApiStatus.Internal
    public PlayerItemMendEvent(@NotNull Player player, @NotNull ItemStack item, @NotNull EquipmentSlot slot, @NotNull ExperienceOrb experienceOrb, int repairAmount) {
        this(player, item, slot, experienceOrb, repairAmount, repairAmount / 2);
    }

    @ApiStatus.Internal
    public PlayerItemMendEvent(@NotNull Player player, @NotNull ItemStack item, @NotNull EquipmentSlot slot, @NotNull ExperienceOrb experienceOrb, int repairAmount, int consumedExperience) {
        super(player);
        this.item = item;
        this.slot = slot;
        this.experienceOrb = experienceOrb;
        this.repairAmount = repairAmount;
        this.consumedExperience = consumedExperience;
    }

    @Deprecated(since="1.19.2", forRemoval=true)
    public PlayerItemMendEvent(@NotNull Player player, @NotNull ItemStack item, @NotNull ExperienceOrb experienceOrb, int repairAmount) {
        this(player, item, null, experienceOrb, repairAmount);
    }

    @NotNull
    public ItemStack getItem() {
        return this.item;
    }

    @NotNull
    public EquipmentSlot getSlot() {
        return this.slot;
    }

    @NotNull
    public ExperienceOrb getExperienceOrb() {
        return this.experienceOrb;
    }

    public int getRepairAmount() {
        return this.repairAmount;
    }

    public void setRepairAmount(int amount) {
        this.repairAmount = amount;
    }

    public int getConsumedExperience() {
        return this.consumedExperience;
    }

    @Deprecated(forRemoval=true, since="1.21")
    @Contract(value="-> fail")
    @NotNull
    public IntUnaryOperator getDurabilityToXpOperation() {
        throw new UnsupportedOperationException("Enchantments use effects to compute xp to durability since 1.21.");
    }

    @Deprecated(forRemoval=true, since="1.21")
    @Contract(value="_ -> fail")
    public void setDurabilityToXpOperation(@NotNull IntUnaryOperator durabilityToXpOp) {
        throw new UnsupportedOperationException("Enchantments use effects to compute xp to durability since 1.21.");
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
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

