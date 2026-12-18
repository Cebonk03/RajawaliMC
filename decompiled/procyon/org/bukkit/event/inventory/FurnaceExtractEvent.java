// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.material.MaterialData;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockExpEvent;

public class FurnaceExtractEvent extends BlockExpEvent
{
    private final Player player;
    private final Material itemType;
    private final int itemAmount;
    
    @ApiStatus.Internal
    public FurnaceExtractEvent(@NotNull final Player player, @NotNull final Block block, @NotNull Material itemType, final int itemAmount, final int exp) {
        super(block, exp);
        this.player = player;
        if (itemType != null && itemType.isLegacy()) {
            itemType = Bukkit.getUnsafe().fromLegacy(new MaterialData(itemType), true);
        }
        this.itemType = itemType;
        this.itemAmount = itemAmount;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public Material getItemType() {
        return this.itemType;
    }
    
    public int getItemAmount() {
        return this.itemAmount;
    }
}
