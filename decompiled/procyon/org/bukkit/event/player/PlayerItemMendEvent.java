// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Contract;
import java.util.function.IntUnaryOperator;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerItemMendEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack item;
    private final EquipmentSlot slot;
    private final ExperienceOrb experienceOrb;
    private final int consumedExperience;
    private int repairAmount;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public PlayerItemMendEvent(@NotNull final Player player, @NotNull final ItemStack item, @NotNull final EquipmentSlot slot, @NotNull final ExperienceOrb experienceOrb, final int repairAmount) {
        this(player, item, slot, experienceOrb, repairAmount, repairAmount / 2);
    }
    
    @ApiStatus.Internal
    public PlayerItemMendEvent(@NotNull final Player player, @NotNull final ItemStack item, @NotNull final EquipmentSlot slot, @NotNull final ExperienceOrb experienceOrb, final int repairAmount, final int consumedExperience) {
        super(player);
        this.item = item;
        this.slot = slot;
        this.experienceOrb = experienceOrb;
        this.repairAmount = repairAmount;
        this.consumedExperience = consumedExperience;
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    public PlayerItemMendEvent(@NotNull final Player player, @NotNull final ItemStack item, @NotNull final ExperienceOrb experienceOrb, final int repairAmount) {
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
    
    public void setRepairAmount(final int amount) {
        this.repairAmount = amount;
    }
    
    public int getConsumedExperience() {
        return this.consumedExperience;
    }
    
    @Deprecated(forRemoval = true, since = "1.21")
    @Contract("-> fail")
    @NotNull
    public IntUnaryOperator getDurabilityToXpOperation() {
        throw new UnsupportedOperationException("Enchantments use effects to compute xp to durability since 1.21.");
    }
    
    @Deprecated(forRemoval = true, since = "1.21")
    @Contract("_ -> fail")
    public void setDurabilityToXpOperation(@NotNull final IntUnaryOperator durabilityToXpOp) {
        throw new UnsupportedOperationException("Enchantments use effects to compute xp to durability since 1.21.");
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancelled) {
        this.cancelled = cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerItemMendEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerItemMendEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
