// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.BlockFace;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockDamageEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final BlockFace blockFace;
    private final ItemStack itemInHand;
    private final Player player;
    private boolean instaBreak;
    private boolean cancelled;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public BlockDamageEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final ItemStack itemInHand, final boolean instaBreak) {
        this(player, block, null, itemInHand, instaBreak);
    }
    
    @ApiStatus.Internal
    public BlockDamageEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final BlockFace blockFace, @NotNull final ItemStack itemInHand, final boolean instaBreak) {
        super(block);
        this.instaBreak = instaBreak;
        this.blockFace = blockFace;
        this.itemInHand = itemInHand;
        this.player = player;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
    }
    
    public boolean getInstaBreak() {
        return this.instaBreak;
    }
    
    public void setInstaBreak(final boolean instaBreak) {
        this.instaBreak = instaBreak;
    }
    
    @NotNull
    public ItemStack getItemInHand() {
        return this.itemInHand;
    }
    
    @NotNull
    public BlockFace getBlockFace() {
        Preconditions.checkState(this.blockFace != null, (Object)"BlockFace is not available for this event, most likely due to a bad constructor call by a plugin");
        return this.blockFace;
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
        return BlockDamageEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockDamageEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
