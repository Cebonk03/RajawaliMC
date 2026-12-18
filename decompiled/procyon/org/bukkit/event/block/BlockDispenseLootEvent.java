// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import java.util.ArrayList;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.jetbrains.annotations.Nullable;
import org.bukkit.loot.LootTable;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockDispenseLootEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private List<ItemStack> dispensedLoot;
    private final LootTable lootTable;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockDispenseLootEvent(@Nullable final Player player, @NotNull final Block block, @NotNull final List<ItemStack> dispensedLoot, @NotNull final LootTable lootTable) {
        super(block);
        this.player = player;
        this.dispensedLoot = dispensedLoot;
        this.lootTable = lootTable;
    }
    
    @NotNull
    public List<ItemStack> getDispensedLoot() {
        return this.dispensedLoot;
    }
    
    public void setDispensedLoot(@Nullable final List<ItemStack> dispensedLoot) {
        this.dispensedLoot = ((dispensedLoot == null) ? new ArrayList<ItemStack>() : dispensedLoot);
    }
    
    @NotNull
    public LootTable getLootTable() {
        return this.lootTable;
    }
    
    @Nullable
    public Player getPlayer() {
        return this.player;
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
        return BlockDispenseLootEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockDispenseLootEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
