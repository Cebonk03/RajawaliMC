// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerHarvestBlockEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Block harvestedBlock;
    private final EquipmentSlot hand;
    private final List<ItemStack> itemsHarvested;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerHarvestBlockEvent(@NotNull final Player player, @NotNull final Block harvestedBlock, @NotNull final EquipmentSlot hand, @NotNull final List<ItemStack> itemsHarvested) {
        super(player);
        this.harvestedBlock = harvestedBlock;
        this.hand = hand;
        this.itemsHarvested = itemsHarvested;
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    @ApiStatus.Internal
    public PlayerHarvestBlockEvent(@NotNull final Player player, @NotNull final Block harvestedBlock, @NotNull final List<ItemStack> itemsHarvested) {
        this(player, harvestedBlock, EquipmentSlot.HAND, itemsHarvested);
    }
    
    @NotNull
    public Block getHarvestedBlock() {
        return this.harvestedBlock;
    }
    
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    @NotNull
    public List<ItemStack> getItemsHarvested() {
        return this.itemsHarvested;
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
        return PlayerHarvestBlockEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerHarvestBlockEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
