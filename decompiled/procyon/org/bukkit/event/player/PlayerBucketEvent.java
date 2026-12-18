// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Nullable;
import org.bukkit.material.MaterialData;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;

public abstract class PlayerBucketEvent extends PlayerEvent implements Cancellable
{
    private final Block block;
    private final Block blockClicked;
    private final BlockFace blockFace;
    private final Material bucket;
    private final EquipmentSlot hand;
    private ItemStack itemStack;
    private boolean cancelled;
    
    @Deprecated(since = "1.14.4", forRemoval = true)
    @ApiStatus.Internal
    public PlayerBucketEvent(@NotNull final Player player, @NotNull final Block blockClicked, @NotNull final BlockFace blockFace, @NotNull final Material bucket, @NotNull final ItemStack itemInHand) {
        this(player, null, blockClicked.getRelative(blockFace), blockFace, bucket, itemInHand, EquipmentSlot.HAND);
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    @ApiStatus.Internal
    public PlayerBucketEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final Block blockClicked, @NotNull final BlockFace blockFace, @NotNull final Material bucket, @NotNull final ItemStack itemInHand) {
        this(player, block, blockClicked, blockFace, bucket, itemInHand, EquipmentSlot.HAND);
    }
    
    @ApiStatus.Internal
    public PlayerBucketEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final Block blockClicked, @NotNull final BlockFace blockFace, @NotNull final Material bucket, @NotNull final ItemStack itemInHand, @NotNull final EquipmentSlot hand) {
        super(player);
        this.block = block;
        this.blockClicked = blockClicked;
        this.blockFace = blockFace;
        this.itemStack = itemInHand;
        if (bucket != null && bucket.isLegacy()) {
            this.bucket = Bukkit.getUnsafe().fromLegacy(new MaterialData(bucket), true);
        }
        else {
            this.bucket = bucket;
        }
        this.hand = hand;
    }
    
    @NotNull
    public final Block getBlock() {
        return this.block;
    }
    
    @NotNull
    public Block getBlockClicked() {
        return this.blockClicked;
    }
    
    @NotNull
    public BlockFace getBlockFace() {
        return this.blockFace;
    }
    
    @NotNull
    public Material getBucket() {
        return this.bucket;
    }
    
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    @Nullable
    public ItemStack getItemStack() {
        return this.itemStack;
    }
    
    public void setItemStack(@Nullable final ItemStack itemStack) {
        this.itemStack = itemStack;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
}
