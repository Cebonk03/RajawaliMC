// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import org.bukkit.inventory.BeaconInventory;

public class CraftInventoryBeacon extends CraftInventory implements BeaconInventory
{
    public CraftInventoryBeacon(final Container beacon) {
        super(beacon);
    }
    
    @Override
    public void setItem(final ItemStack item) {
        this.setItem(0, item);
    }
    
    @Override
    public ItemStack getItem() {
        return this.getItem(0);
    }
}
