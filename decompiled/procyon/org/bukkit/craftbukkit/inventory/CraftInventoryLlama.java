// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import org.bukkit.inventory.LlamaInventory;

public class CraftInventoryLlama extends CraftInventorySaddledMount implements LlamaInventory
{
    public CraftInventoryLlama(final Container inventory, final Container bodyArmorInventory, final Container saddleInventory) {
        super(inventory, bodyArmorInventory, saddleInventory);
    }
    
    @Override
    public ItemStack getDecor() {
        return this.getArmor();
    }
    
    @Override
    public void setDecor(final ItemStack stack) {
        this.setArmor(stack);
    }
}
