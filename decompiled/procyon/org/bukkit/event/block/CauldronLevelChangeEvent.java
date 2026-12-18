// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import com.google.common.base.Preconditions;
import org.bukkit.block.data.BlockData;
import org.bukkit.Material;
import org.bukkit.block.data.Levelled;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class CauldronLevelChangeEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity entity;
    private final ChangeReason reason;
    private final BlockState newState;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public CauldronLevelChangeEvent(@NotNull final Block block, @Nullable final Entity entity, @NotNull final ChangeReason reason, @NotNull final BlockState newBlock) {
        super(block);
        this.entity = entity;
        this.reason = reason;
        this.newState = newBlock;
    }
    
    @Nullable
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    public ChangeReason getReason() {
        return this.reason;
    }
    
    @NotNull
    public BlockState getNewState() {
        return this.newState;
    }
    
    @Deprecated(since = "1.17")
    public int getOldLevel() {
        final BlockData oldBlock = this.getBlock().getBlockData();
        return (oldBlock instanceof Levelled) ? ((Levelled)oldBlock).getLevel() : ((oldBlock.getMaterial() == Material.CAULDRON) ? 0 : 3);
    }
    
    @Deprecated(since = "1.17")
    public int getNewLevel() {
        final BlockData newBlock = this.newState.getBlockData();
        return (newBlock instanceof Levelled) ? ((Levelled)newBlock).getLevel() : ((newBlock.getMaterial() == Material.CAULDRON) ? 0 : 3);
    }
    
    @Deprecated(since = "1.17")
    public void setNewLevel(final int newLevel) {
        Preconditions.checkArgument(0 <= newLevel && newLevel <= 3, "Cauldron level out of bounds 0 <= %s <= 3", newLevel);
        if (newLevel == 0) {
            this.newState.setType(Material.CAULDRON);
        }
        else if (this.newState.getBlockData() instanceof final Levelled levelled) {
            levelled.setLevel(newLevel);
        }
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
        return CauldronLevelChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return CauldronLevelChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum ChangeReason
    {
        BUCKET_FILL, 
        BUCKET_EMPTY, 
        BOTTLE_FILL, 
        BOTTLE_EMPTY, 
        BANNER_WASH, 
        ARMOR_WASH, 
        SHULKER_WASH, 
        EXTINGUISH, 
        EVAPORATE, 
        NATURAL_FILL, 
        UNKNOWN;
    }
}
