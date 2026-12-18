/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.block;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlockCanBuildEvent
extends BlockEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Player player;
    private final EquipmentSlot hand;
    protected BlockData blockData;
    protected boolean buildable;
    private static transient /* synthetic */ String SpXixKhasK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.13.2", forRemoval=true)
    @ApiStatus.Internal
    public BlockCanBuildEvent(@NotNull Block block, @NotNull BlockData type, boolean canBuild) {
        this(block, null, type, canBuild, EquipmentSlot.HAND);
    }

    @Deprecated(forRemoval=true)
    @ApiStatus.Internal
    public BlockCanBuildEvent(@NotNull Block block, @Nullable Player player, @NotNull BlockData type, boolean canBuild) {
        this(block, player, type, canBuild, EquipmentSlot.HAND);
    }

    @ApiStatus.Internal
    public BlockCanBuildEvent(@NotNull Block block, @Nullable Player player, @NotNull BlockData type, boolean canBuild, @NotNull EquipmentSlot hand) {
        super(block);
        this.player = player;
        this.buildable = canBuild;
        this.blockData = type;
        this.hand = hand;
    }

    @Nullable
    public Player getPlayer() {
        return this.player;
    }

    @NotNull
    public Material getMaterial() {
        return this.blockData.getMaterial();
    }

    @NotNull
    public BlockData getBlockData() {
        return this.blockData.clone();
    }

    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
    }

    public boolean isBuildable() {
        return this.buildable;
    }

    public void setBuildable(boolean cancel) {
        this.buildable = cancel;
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

