// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class PlayerBucketEmptyEvent extends PlayerBucketEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @Deprecated(since = "1.14.4", forRemoval = true)
    @ApiStatus.Internal
    public PlayerBucketEmptyEvent(@NotNull final Player player, @NotNull final Block blockClicked, @NotNull final BlockFace blockFace, @NotNull final Material bucket, @NotNull final ItemStack itemInHand) {
        super(player, blockClicked, blockFace, bucket, itemInHand);
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    @ApiStatus.Internal
    public PlayerBucketEmptyEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final Block blockClicked, @NotNull final BlockFace blockFace, @NotNull final Material bucket, @NotNull final ItemStack itemInHand) {
        super(player, block, blockClicked, blockFace, bucket, itemInHand);
    }
    
    @ApiStatus.Internal
    public PlayerBucketEmptyEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final Block blockClicked, @NotNull final BlockFace blockFace, @NotNull final Material bucket, @NotNull final ItemStack itemInHand, @NotNull final EquipmentSlot hand) {
        super(player, block, blockClicked, blockFace, bucket, itemInHand, hand);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerBucketEmptyEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerBucketEmptyEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
