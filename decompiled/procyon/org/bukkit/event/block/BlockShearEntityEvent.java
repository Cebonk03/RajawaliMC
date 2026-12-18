// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import java.util.Collection;
import java.util.Collections;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockShearEntityEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity sheared;
    private final ItemStack tool;
    private List<ItemStack> drops;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockShearEntityEvent(@NotNull final Block dispenser, @NotNull final Entity sheared, @NotNull final ItemStack tool, @NotNull final List<ItemStack> drops) {
        super(dispenser);
        this.sheared = sheared;
        this.tool = tool;
        this.drops = drops;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.sheared;
    }
    
    @NotNull
    public ItemStack getTool() {
        return this.tool.clone();
    }
    
    @NotNull
    public List<ItemStack> getDrops() {
        return Collections.unmodifiableList((List<? extends ItemStack>)this.drops);
    }
    
    public void setDrops(@NotNull final List<ItemStack> drops) {
        this.drops = List.copyOf((Collection<? extends ItemStack>)drops);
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
        return BlockShearEntityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockShearEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
