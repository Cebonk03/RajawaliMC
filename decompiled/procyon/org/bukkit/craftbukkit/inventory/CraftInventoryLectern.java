// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.block.Lectern;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import org.bukkit.inventory.LecternInventory;

public class CraftInventoryLectern extends CraftInventory implements LecternInventory
{
    public MenuProvider provider;
    
    public CraftInventoryLectern(final Container inventory) {
        super(inventory);
        if (inventory instanceof LecternBlockEntity.LecternInventory) {
            this.provider = ((LecternBlockEntity.LecternInventory)inventory).getLectern();
        }
    }
    
    @Override
    public Lectern getHolder() {
        return (Lectern)super.inventory.getOwner();
    }
}
