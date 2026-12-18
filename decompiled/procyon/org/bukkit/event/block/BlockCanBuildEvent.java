// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class BlockCanBuildEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final EquipmentSlot hand;
    protected BlockData blockData;
    protected boolean buildable;
    
    @Deprecated(since = "1.13.2", forRemoval = true)
    @ApiStatus.Internal
    public BlockCanBuildEvent(@NotNull final Block block, @NotNull final BlockData type, final boolean canBuild) {
        this(block, null, type, canBuild, EquipmentSlot.HAND);
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public BlockCanBuildEvent(@NotNull final Block block, @Nullable final Player player, @NotNull final BlockData type, final boolean canBuild) {
        this(block, player, type, canBuild, EquipmentSlot.HAND);
    }
    
    @ApiStatus.Internal
    public BlockCanBuildEvent(@NotNull final Block block, @Nullable final Player player, @NotNull final BlockData type, final boolean canBuild, @NotNull final EquipmentSlot hand) {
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
    
    public void setBuildable(final boolean cancel) {
        this.buildable = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockCanBuildEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockCanBuildEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
