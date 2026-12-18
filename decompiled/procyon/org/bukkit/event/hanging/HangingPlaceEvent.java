// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.hanging;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Hanging;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class HangingPlaceEvent extends HangingEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final Block block;
    private final BlockFace blockFace;
    private final EquipmentSlot hand;
    private final ItemStack itemStack;
    private boolean cancelled;
    
    @Deprecated(since = "1.17.1")
    @ApiStatus.Internal
    public HangingPlaceEvent(@NotNull final Hanging hanging, @Nullable final Player player, @NotNull final Block block, @NotNull final BlockFace blockFace, @Nullable final EquipmentSlot hand) {
        this(hanging, player, block, blockFace, hand, null);
    }
    
    @ApiStatus.Internal
    public HangingPlaceEvent(@NotNull final Hanging hanging, @Nullable final Player player, @NotNull final Block block, @NotNull final BlockFace blockFace, @Nullable final EquipmentSlot hand, @Nullable final ItemStack itemStack) {
        super(hanging);
        this.player = player;
        this.block = block;
        this.blockFace = blockFace;
        this.hand = hand;
        this.itemStack = itemStack;
    }
    
    @Nullable
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public Block getBlock() {
        return this.block;
    }
    
    @NotNull
    public BlockFace getBlockFace() {
        return this.blockFace;
    }
    
    @Nullable
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    @Nullable
    public ItemStack getItemStack() {
        return this.itemStack;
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
        return HangingPlaceEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return HangingPlaceEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
