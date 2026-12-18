// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.enchantment;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.view.EnchantmentView;
import org.jetbrains.annotations.NotNull;
import org.bukkit.enchantments.EnchantmentOffer;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.inventory.InventoryEvent;

public class PrepareItemEnchantEvent extends InventoryEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player enchanter;
    private final Block table;
    private final ItemStack item;
    private final EnchantmentOffer[] offers;
    private final int bonus;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PrepareItemEnchantEvent(@NotNull final Player enchanter, @NotNull final EnchantmentView view, @NotNull final Block table, @NotNull final ItemStack item, @Nullable final EnchantmentOffer[] offers, final int bonus) {
        super(view);
        this.enchanter = enchanter;
        this.table = table;
        this.item = item;
        this.offers = offers;
        this.bonus = bonus;
    }
    
    @NotNull
    @Override
    public EnchantmentView getView() {
        return (EnchantmentView)super.getView();
    }
    
    @NotNull
    public Player getEnchanter() {
        return this.enchanter;
    }
    
    @NotNull
    public Block getEnchantBlock() {
        return this.table;
    }
    
    @NotNull
    public ItemStack getItem() {
        return this.item;
    }
    
    @Deprecated(since = "1.20.5")
    @NotNull
    public int[] getExpLevelCostsOffered() {
        final int[] levelOffers = new int[this.offers.length];
        for (int i = 0; i < this.offers.length; ++i) {
            levelOffers[i] = ((this.offers[i] != null) ? this.offers[i].getCost() : 0);
        }
        return levelOffers;
    }
    
    @Nullable
    public EnchantmentOffer[] getOffers() {
        return this.offers;
    }
    
    public int getEnchantmentBonus() {
        return this.bonus;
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
        return PrepareItemEnchantEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PrepareItemEnchantEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
