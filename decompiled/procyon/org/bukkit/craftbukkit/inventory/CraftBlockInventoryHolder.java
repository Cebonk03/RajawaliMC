// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import net.minecraft.world.inventory.ContainerLevelAccess;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.Container;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.inventory.Inventory;
import org.bukkit.block.Block;
import org.bukkit.inventory.BlockInventoryHolder;

public class CraftBlockInventoryHolder implements BlockInventoryHolder
{
    private final Block block;
    private final Inventory inventory;
    
    public CraftBlockInventoryHolder(final LevelAccessor levelAccessor, final BlockPos pos, final Container container) {
        this.block = CraftBlock.at(levelAccessor, pos);
        this.inventory = new CraftInventory(container);
    }
    
    public CraftBlockInventoryHolder(final ContainerLevelAccess levelAccess, final Inventory inventory) {
        Preconditions.checkArgument(levelAccess.isBlock());
        this.block = CraftBlock.at(levelAccess.getWorld(), levelAccess.getPosition());
        this.inventory = inventory;
    }
    
    @Override
    public Block getBlock() {
        return this.block;
    }
    
    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
}
