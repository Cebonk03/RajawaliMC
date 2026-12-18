// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.block.Jukebox;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import org.bukkit.inventory.JukeboxInventory;

public class CraftInventoryJukebox extends CraftInventory implements JukeboxInventory
{
    public CraftInventoryJukebox(final Container inventory) {
        super(inventory);
    }
    
    @Override
    public void setRecord(final ItemStack item) {
        if (item == null) {
            super.inventory.removeItem(0, 0);
        }
        else {
            this.setItem(0, item);
        }
    }
    
    @Override
    public ItemStack getRecord() {
        return this.getItem(0);
    }
    
    @Override
    public Jukebox getHolder() {
        return (Jukebox)super.inventory.getOwner();
    }
}
