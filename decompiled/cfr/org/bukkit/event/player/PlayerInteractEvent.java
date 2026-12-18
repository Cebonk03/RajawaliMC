/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerInteractEvent
extends PlayerEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Action action;
    private final ItemStack item;
    private final Block blockClicked;
    private final BlockFace blockFace;
    private final EquipmentSlot hand;
    private final Vector clickedPosition;
    private Event.Result useItemInHand;
    private Event.Result useClickedBlock;
    private final InteractSource source;
    private static transient /* synthetic */ String OeLEuKojse = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerInteractEvent(@NotNull Player player, @NotNull Action action, @Nullable ItemStack item, @Nullable Block clickedBlock, @NotNull BlockFace clickedFace) {
        this(player, action, item, clickedBlock, clickedFace, EquipmentSlot.HAND);
    }

    @ApiStatus.Internal
    public PlayerInteractEvent(@NotNull Player player, @NotNull Action action, @Nullable ItemStack item, @Nullable Block clickedBlock, @NotNull BlockFace clickedFace, @Nullable EquipmentSlot hand) {
        this(player, action, item, clickedBlock, clickedFace, hand, null, InteractSource.UNKNOWN);
    }

    @ApiStatus.Internal
    public PlayerInteractEvent(@NotNull Player player, @NotNull Action action, @Nullable ItemStack item, @Nullable Block clickedBlock, @NotNull BlockFace clickedFace, @Nullable EquipmentSlot hand, @Nullable Vector clickedPosition) {
        this(player, action, item, clickedBlock, clickedFace, hand, clickedPosition, InteractSource.UNKNOWN);
    }

    public PlayerInteractEvent(@NotNull Player player, @NotNull Action action, @Nullable ItemStack item, @Nullable Block clickedBlock, @NotNull BlockFace clickedFace, @Nullable EquipmentSlot hand, @Nullable Vector clickedPosition, @NotNull InteractSource source) {
        super(player);
        this.action = action;
        this.item = item;
        this.blockClicked = clickedBlock;
        this.blockFace = clickedFace;
        this.hand = hand;
        this.clickedPosition = clickedPosition;
        this.useItemInHand = Event.Result.DEFAULT;
        this.useClickedBlock = clickedBlock == null ? Event.Result.DENY : Event.Result.ALLOW;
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

    @Override
    @Deprecated(since="1.14")
    public boolean isCancelled() {
        return this.useInteractedBlock() == Event.Result.DENY;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.setUseInteractedBlock(cancel ? Event.Result.DENY : (this.useInteractedBlock() == Event.Result.DENY ? Event.Result.DEFAULT : this.useInteractedBlock()));
        this.setUseItemInHand(cancel ? Event.Result.DENY : (this.useItemInHand() == Event.Result.DENY ? Event.Result.DEFAULT : this.useItemInHand()));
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
        if (!this.hasItem()) {
            return false;
        }
        return this.item.getType().isBlock();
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
    public Event.Result useInteractedBlock() {
        return this.useClickedBlock;
    }

    public void setUseInteractedBlock(@NotNull Event.Result useInteractedBlock) {
        this.useClickedBlock = useInteractedBlock;
    }

    @NotNull
    public Event.Result useItemInHand() {
        return this.useItemInHand;
    }

    public void setUseItemInHand(@NotNull Event.Result useItemInHand) {
        this.useItemInHand = useItemInHand;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

