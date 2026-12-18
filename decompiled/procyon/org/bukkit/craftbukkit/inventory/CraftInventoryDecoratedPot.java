// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.InventoryHolder;
import org.bukkit.block.DecoratedPot;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import org.bukkit.inventory.DecoratedPotInventory;

public class CraftInventoryDecoratedPot extends CraftInventory implements DecoratedPotInventory
{
    public CraftInventoryDecoratedPot(final Container inventory) {
        super(inventory);
    }
    
    @Override
    public void setItem(final ItemStack item) {
        this.setItem(0, item);
    }
    
    @Override
    public ItemStack getItem() {
        return this.getItem(0);
    }
    
    @Override
    public DecoratedPot getHolder() {
        return (DecoratedPot)super.inventory.getOwner();
    }
}
