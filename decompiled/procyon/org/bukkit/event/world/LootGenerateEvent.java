// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import java.util.Collection;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTable;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class LootGenerateEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity entity;
    private final InventoryHolder inventoryHolder;
    private final LootTable lootTable;
    private final LootContext lootContext;
    private final List<ItemStack> loot;
    private final boolean plugin;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public LootGenerateEvent(@NotNull final World world, @Nullable final Entity entity, @Nullable final InventoryHolder inventoryHolder, @NotNull final LootTable lootTable, @NotNull final LootContext lootContext, @NotNull final List<ItemStack> items, final boolean plugin) {
        super(world);
        this.entity = entity;
        this.inventoryHolder = inventoryHolder;
        this.lootTable = lootTable;
        this.lootContext = lootContext;
        this.loot = items;
        this.plugin = plugin;
    }
    
    @Nullable
    public Entity getEntity() {
        return this.entity;
    }
    
    @Nullable
    public InventoryHolder getInventoryHolder() {
        return this.inventoryHolder;
    }
    
    @NotNull
    public LootTable getLootTable() {
        return this.lootTable;
    }
    
    @NotNull
    public LootContext getLootContext() {
        return this.lootContext;
    }
    
    public void setLoot(@Nullable final Collection<ItemStack> loot) {
        this.loot.clear();
        if (loot != null) {
            this.loot.addAll(loot);
        }
    }
    
    @NotNull
    public List<ItemStack> getLoot() {
        return this.loot;
    }
    
    public boolean isPlugin() {
        return this.plugin;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return LootGenerateEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return LootGenerateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
