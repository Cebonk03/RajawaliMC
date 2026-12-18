// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import org.apache.commons.lang3.ArrayUtils;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.Container;
import org.bukkit.inventory.SaddledMountInventory;

public class CraftInventorySaddledMount extends CraftInventory implements SaddledMountInventory
{
    private final Container bodyArmorInventory;
    private final Container saddleInventory;
    
    public CraftInventorySaddledMount(final Container inventory, final Container bodyArmorInventory, final Container saddleInventory) {
        super(inventory);
        this.bodyArmorInventory = bodyArmorInventory;
        this.saddleInventory = saddleInventory;
    }
    
    @Override
    public ItemStack getSaddle() {
        return this.getItem(0);
    }
    
    @Override
    public void setSaddle(final ItemStack stack) {
        this.setItem(0, stack);
    }
    
    public Container getMainInventory() {
        return super.inventory;
    }
    
    public Container getArmorInventory() {
        return this.bodyArmorInventory;
    }
    
    public Container getSaddleInventory() {
        return this.saddleInventory;
    }
    
    public ItemStack getArmor() {
        return this.getItem(1);
    }
    
    public void setArmor(final ItemStack armor) {
        this.setItem(1, armor);
    }
    
    @Override
    public int getSize() {
        return this.getMainInventory().getContainerSize() + this.getArmorInventory().getContainerSize() + this.getSaddleInventory().getContainerSize();
    }
    
    @Override
    public boolean isEmpty() {
        return this.getMainInventory().isEmpty() && this.getArmorInventory().isEmpty() && this.getSaddleInventory().isEmpty();
    }
    
    @Override
    public ItemStack[] getContents() {
        final ItemStack[] items = new ItemStack[this.getSize()];
        items[0] = this.getSaddle();
        items[1] = this.getArmor();
        for (int i = 2; i < items.length; ++i) {
            final net.minecraft.world.item.ItemStack item = this.getMainInventory().getItem(i - 2);
            items[i] = (item.isEmpty() ? null : CraftItemStack.asCraftMirror(item));
        }
        return items;
    }
    
    @Override
    public void setContents(final ItemStack[] items) {
        Preconditions.checkArgument(items.length <= this.getSize(), "Invalid inventory size (%s); expected %s or less", items.length, this.getSize());
        this.setSaddle(ArrayUtils.get(items, 0));
        this.setArmor(ArrayUtils.get(items, 1));
        for (int i = 2; i < this.getSize(); ++i) {
            final net.minecraft.world.item.ItemStack item = (i >= items.length) ? net.minecraft.world.item.ItemStack.EMPTY : CraftItemStack.asNMSCopy(items[i]);
            this.getMainInventory().setItem(i - 2, item);
        }
    }
    
    @Override
    public ItemStack getItem(final int index) {
        if (index == 0) {
            final net.minecraft.world.item.ItemStack item = this.getSaddleInventory().getItem(0);
            return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
        }
        if (index == 1) {
            final net.minecraft.world.item.ItemStack item = this.getArmorInventory().getItem(0);
            return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
        }
        int shiftedIndex;
        if ((shiftedIndex = index) > 0) {
            --shiftedIndex;
        }
        if (index > 1) {
            --shiftedIndex;
        }
        final net.minecraft.world.item.ItemStack item2 = this.getMainInventory().getItem(shiftedIndex);
        return item2.isEmpty() ? null : CraftItemStack.asCraftMirror(item2);
    }
    
    @Override
    public void setItem(final int index, final ItemStack item) {
        if (index == 0) {
            this.getSaddleInventory().setItem(0, CraftItemStack.asNMSCopy(item));
        }
        else if (index == 1) {
            this.getArmorInventory().setItem(0, CraftItemStack.asNMSCopy(item));
        }
        else {
            int shiftedIndex;
            if ((shiftedIndex = index) > 0) {
                --shiftedIndex;
            }
            if (index > 1) {
                --shiftedIndex;
            }
            this.getMainInventory().setItem(shiftedIndex, CraftItemStack.asNMSCopy(item));
        }
    }
}
