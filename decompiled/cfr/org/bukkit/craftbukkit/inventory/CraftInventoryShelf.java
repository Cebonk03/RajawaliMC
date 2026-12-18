/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import org.bukkit.block.Shelf;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ShelfInventory;

public class CraftInventoryShelf
extends CraftInventory
implements ShelfInventory {
    private static transient /* synthetic */ String afqzEdOqZV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftInventoryShelf(ShelfBlockEntity inventory) {
        super(inventory);
    }

    @Override
    public void setItem(int index, org.bukkit.inventory.ItemStack item) {
        ItemStack nms = CraftItemStack.asNMSCopy(item);
        if (nms.isEmpty()) {
            this.getInventory().removeItemNoUpdate(index);
        } else {
            this.getInventory().setItem(index, nms);
        }
    }

    @Override
    public Shelf getHolder() {
        return (Shelf)this.inventory.getOwner();
    }
}

