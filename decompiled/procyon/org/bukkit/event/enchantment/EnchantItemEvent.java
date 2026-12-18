// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.enchantment;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import java.util.HashMap;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;
import org.bukkit.enchantments.Enchantment;
import java.util.Map;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.inventory.InventoryEvent;

public class EnchantItemEvent extends InventoryEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player enchanter;
    private final Block table;
    private ItemStack item;
    private int level;
    private final Map<Enchantment, Integer> enchants;
    private final Enchantment enchantmentHint;
    private final int levelHint;
    private final int button;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EnchantItemEvent(@NotNull final Player enchanter, @NotNull final InventoryView view, @NotNull final Block table, @NotNull final ItemStack item, final int level, @NotNull final Map<Enchantment, Integer> enchants, @NotNull final Enchantment enchantmentHint, final int levelHint, final int button) {
        super(view);
        this.enchanter = enchanter;
        this.table = table;
        this.item = item;
        this.level = level;
        this.enchants = new HashMap<Enchantment, Integer>(enchants);
        this.enchantmentHint = enchantmentHint;
        this.levelHint = levelHint;
        this.button = button;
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
    
    public void setItem(@NotNull final ItemStack item) {
        this.item = item;
    }
    
    public int getExpLevelCost() {
        return this.level;
    }
    
    public void setExpLevelCost(final int level) {
        Preconditions.checkArgument(level > 0, (Object)"The cost must be greater than 0!");
        this.level = level;
    }
    
    @NotNull
    public Map<Enchantment, Integer> getEnchantsToAdd() {
        return this.enchants;
    }
    
    @NotNull
    public Enchantment getEnchantmentHint() {
        return this.enchantmentHint;
    }
    
    public int getLevelHint() {
        return this.levelHint;
    }
    
    public int whichButton() {
        return this.button;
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
        return EnchantItemEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EnchantItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
