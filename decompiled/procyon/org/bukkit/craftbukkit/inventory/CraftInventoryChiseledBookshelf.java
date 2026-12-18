// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.block.ChiseledBookshelf;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import org.bukkit.inventory.ChiseledBookshelfInventory;

public class CraftInventoryChiseledBookshelf extends CraftInventory implements ChiseledBookshelfInventory
{
    public CraftInventoryChiseledBookshelf(final ChiseledBookShelfBlockEntity inventory) {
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
    public ChiseledBookshelf getHolder() {
        return (ChiseledBookshelf)super.inventory.getOwner();
    }
}
