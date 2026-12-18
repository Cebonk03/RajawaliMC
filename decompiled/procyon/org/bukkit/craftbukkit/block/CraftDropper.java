// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.block.BlockState;
import org.bukkit.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropperBlock;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.Material;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Dropper;
import net.minecraft.world.level.block.entity.DropperBlockEntity;

public class CraftDropper extends CraftLootable<DropperBlockEntity> implements Dropper
{
    public CraftDropper(final World world, final DropperBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftDropper(final CraftDropper state, final Location location) {
        super(state, location);
    }
    
    @Override
    public Inventory getSnapshotInventory() {
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getSnapshot());
    }
    
    @Override
    public Inventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventory(((CraftBlockEntityState<net.minecraft.world.Container>)this).getBlockEntity());
    }
    
    @Override
    public void drop() {
        this.ensureNoWorldGeneration();
        final Block block = this.getBlock();
        if (block.getType() == Material.DROPPER) {
            final CraftWorld world = (CraftWorld)this.getWorld();
            final DropperBlock drop = (DropperBlock)Blocks.DROPPER;
            drop.dispenseFrom(world.getHandle(), this.getHandle(), this.getPosition());
        }
    }
    
    @Override
    public CraftDropper copy() {
        return new CraftDropper(this, null);
    }
    
    @Override
    public CraftDropper copy(final Location location) {
        return new CraftDropper(this, location);
    }
}
