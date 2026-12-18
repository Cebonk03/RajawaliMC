// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.bukkit.Location;
import org.bukkit.Material;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.Event;
import org.bukkit.util.Vector;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.block.Action;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerInteractEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Action action;
    private final ItemStack item;
    private final Block blockClicked;
    private final BlockFace blockFace;
    private final EquipmentSlot hand;
    private final Vector clickedPosition;
    private Result useItemInHand;
    private Result useClickedBlock;
    private final InteractSource source;
    
    @ApiStatus.Internal
    public PlayerInteractEvent(@NotNull final Player player, @NotNull final Action action, @Nullable final ItemStack item, @Nullable final Block clickedBlock, @NotNull final BlockFace clickedFace) {
        this(player, action, item, clickedBlock, clickedFace, EquipmentSlot.HAND);
    }
    
    @ApiStatus.Internal
    public PlayerInteractEvent(@NotNull final Player player, @NotNull final Action action, @Nullable final ItemStack item, @Nullable final Block clickedBlock, @NotNull final BlockFace clickedFace, @Nullable final EquipmentSlot hand) {
        this(player, action, item, clickedBlock, clickedFace, hand, null, InteractSource.UNKNOWN);
    }
    
    @ApiStatus.Internal
    public PlayerInteractEvent(@NotNull final Player player, @NotNull final Action action, @Nullable final ItemStack item, @Nullable final Block clickedBlock, @NotNull final BlockFace clickedFace, @Nullable final EquipmentSlot hand, @Nullable final Vector clickedPosition) {
        this(player, action, item, clickedBlock, clickedFace, hand, clickedPosition, InteractSource.UNKNOWN);
    }
    
    public PlayerInteractEvent(@NotNull final Player player, @NotNull final Action action, @Nullable final ItemStack item, @Nullable final Block clickedBlock, @NotNull final BlockFace clickedFace, @Nullable final EquipmentSlot hand, @Nullable final Vector clickedPosition, @NotNull final InteractSource source) {
        super(player);
        this.action = action;
        this.item = item;
        this.blockClicked = clickedBlock;
        this.blockFace = clickedFace;
        this.hand = hand;
        this.clickedPosition = clickedPosition;
        this.useItemInHand = Result.DEFAULT;
        this.useClickedBlock = ((clickedBlock == null) ? Result.DENY : Result.ALLOW);
        this.source = source;
    }
    
    @NotNull
    public InteractSource getSource() {
        return this.source;
    }
    
    @NotNull
    public Action getAction() {
        return this.action;
    }
    
    @Deprecated(since = "1.14")
    @Override
    public boolean isCancelled() {
        return this.useInteractedBlock() == Result.DENY;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.setUseInteractedBlock(cancel ? Result.DENY : ((this.useInteractedBlock() == Result.DENY) ? Result.DEFAULT : this.useInteractedBlock()));
        this.setUseItemInHand(cancel ? Result.DENY : ((this.useItemInHand() == Result.DENY) ? Result.DEFAULT : this.useItemInHand()));
    }
    
    @Nullable
    public ItemStack getItem() {
        return this.item;
    }
    
    @NotNull
    public Material getMaterial() {
        if (!this.hasItem()) {
            return Material.AIR;
        }
        return this.item.getType();
    }
    
    public boolean hasBlock() {
        return this.blockClicked != null;
    }
    
    public boolean hasItem() {
        return this.item != null;
    }
    
    public boolean isBlockInHand() {
        return this.hasItem() && this.item.getType().isBlock();
    }
    
    @Nullable
    public Block getClickedBlock() {
        return this.blockClicked;
    }
    
    @NotNull
    public BlockFace getBlockFace() {
        return this.blockFace;
    }
    
    @Nullable
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    @Deprecated
    @Nullable
    public Vector getClickedPosition() {
        if (this.clickedPosition == null) {
            return null;
        }
        return this.clickedPosition.clone();
    }
    
    @Nullable
    public Location getInteractionPoint() {
        if (this.blockClicked == null || this.clickedPosition == null) {
            return null;
        }
        return this.blockClicked.getLocation().add(this.clickedPosition);
    }
    
    @NotNull
    public Result useInteractedBlock() {
        return this.useClickedBlock;
    }
    
    public void setUseInteractedBlock(@NotNull final Result useInteractedBlock) {
        this.useClickedBlock = useInteractedBlock;
    }
    
    @NotNull
    public Result useItemInHand() {
        return this.useItemInHand;
    }
    
    public void setUseItemInHand(@NotNull final Result useItemInHand) {
        this.useItemInHand = useItemInHand;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerInteractEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerInteractEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
