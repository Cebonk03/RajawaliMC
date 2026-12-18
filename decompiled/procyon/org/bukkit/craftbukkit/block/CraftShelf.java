// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.inventory.CraftInventoryShelf;
import org.bukkit.inventory.ShelfInventory;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Shelf;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;

public class CraftShelf extends CraftBlockEntityState<ShelfBlockEntity> implements Shelf
{
    public CraftShelf(final World world, final ShelfBlockEntity blockEntity) {
        super(world, blockEntity);
    }
    
    protected CraftShelf(final CraftShelf state, final Location location) {
        super(state, location);
    }
    
    @Override
    public ShelfInventory getSnapshotInventory() {
        return new CraftInventoryShelf(this.getSnapshot());
    }
    
    @Override
    public ShelfInventory getInventory() {
        if (!this.isPlaced()) {
            return this.getSnapshotInventory();
        }
        return new CraftInventoryShelf(this.getBlockEntity());
    }
    
    @Override
    public CraftBlockEntityState<ShelfBlockEntity> copy() {
        return new CraftShelf(this, null);
    }
    
    @Override
    public CraftBlockEntityState<ShelfBlockEntity> copy(final Location location) {
        return new CraftShelf(this, location);
    }
}
