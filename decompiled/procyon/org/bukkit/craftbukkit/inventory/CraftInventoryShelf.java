// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.block.Shelf;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import org.bukkit.inventory.ShelfInventory;

public class CraftInventoryShelf extends CraftInventory implements ShelfInventory
{
    public CraftInventoryShelf(final ShelfBlockEntity inventory) {
        super(inventory);
    }
    
    @Override
    public void setItem(final int index, final ItemStack item) {
        final net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(item);
        if (nms.isEmpty()) {
            this.getInventory().removeItemNoUpdate(index);
        }
        else {
            this.getInventory().setItem(index, nms);
        }
    }
    
    @Override
    public Shelf getHolder() {
        return (Shelf)super.inventory.getOwner();
    }
}
