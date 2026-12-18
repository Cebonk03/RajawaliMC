// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;

public class CraftResultInventory extends CraftInventory
{
    private final Container resultInventory;
    
    public CraftResultInventory(final Container inventory, final Container resultInventory) {
        super(inventory);
        this.resultInventory = resultInventory;
    }
    
    public Container getResultInventory() {
        return this.resultInventory;
    }
    
    public Container getIngredientsInventory() {
        return super.inventory;
    }
    
    @Override
    public ItemStack getItem(final int slot) {
        if (slot < this.getIngredientsInventory().getContainerSize()) {
            final net.minecraft.world.item.ItemStack item = this.getIngredientsInventory().getItem(slot);
            return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
        }
        final net.minecraft.world.item.ItemStack item = this.getResultInventory().getItem(slot - this.getIngredientsInventory().getContainerSize());
        return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
    }
    
    @Override
    public void setItem(final int index, final ItemStack item) {
        if (index < this.getIngredientsInventory().getContainerSize()) {
            this.getIngredientsInventory().setItem(index, CraftItemStack.asNMSCopy(item));
        }
        else {
            this.getResultInventory().setItem(index - this.getIngredientsInventory().getContainerSize(), CraftItemStack.asNMSCopy(item));
        }
    }
    
    @Override
    public int getSize() {
        return this.getResultInventory().getContainerSize() + this.getIngredientsInventory().getContainerSize();
    }
}
