// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.RecipeHolder;
import org.bukkit.inventory.Recipe;
import java.util.List;
import java.util.Arrays;
import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.Container;
import org.bukkit.inventory.CraftingInventory;

public class CraftInventoryCrafting extends CraftInventory implements CraftingInventory
{
    private final Container resultInventory;
    
    public CraftInventoryCrafting(final CraftingContainer inventory, final Container resultInventory) {
        super(inventory);
        this.resultInventory = resultInventory;
    }
    
    public Container getResultInventory() {
        return this.resultInventory;
    }
    
    public CraftingContainer getMatrixInventory() {
        return (CraftingContainer)super.inventory;
    }
    
    @Override
    public int getSize() {
        return this.getResultInventory().getContainerSize() + this.getMatrixInventory().getContainerSize();
    }
    
    @Override
    public void setContents(final ItemStack[] items) {
        Preconditions.checkArgument(items.length <= this.getSize(), "Invalid inventory size (%s); expected %s or less", items.length, this.getSize());
        this.setContents(items[0], Arrays.copyOfRange(items, 1, items.length));
    }
    
    @Override
    public ItemStack[] getContents() {
        final ItemStack[] items = new ItemStack[this.getSize()];
        List<net.minecraft.world.item.ItemStack> mcResultItems;
        int i;
        for (mcResultItems = this.getResultInventory().getContents(), i = 0, i = 0; i < mcResultItems.size(); ++i) {
            items[i] = CraftItemStack.asCraftMirror(mcResultItems.get(i));
        }
        final List<net.minecraft.world.item.ItemStack> mcItems = this.getMatrixInventory().getContents();
        for (int j = 0; j < mcItems.size(); ++j) {
            items[i + j] = CraftItemStack.asCraftMirror(mcItems.get(j));
        }
        return items;
    }
    
    public void setContents(final ItemStack result, final ItemStack[] contents) {
        this.setResult(result);
        this.setMatrix(contents);
    }
    
    @Override
    public CraftItemStack getItem(final int index) {
        if (index < this.getResultInventory().getContainerSize()) {
            final net.minecraft.world.item.ItemStack item = this.getResultInventory().getItem(index);
            return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
        }
        final net.minecraft.world.item.ItemStack item = this.getMatrixInventory().getItem(index - this.getResultInventory().getContainerSize());
        return item.isEmpty() ? null : CraftItemStack.asCraftMirror(item);
    }
    
    @Override
    public void setItem(final int index, final ItemStack item) {
        if (index < this.getResultInventory().getContainerSize()) {
            this.getResultInventory().setItem(index, CraftItemStack.asNMSCopy(item));
        }
        else {
            this.getMatrixInventory().setItem(index - this.getResultInventory().getContainerSize(), CraftItemStack.asNMSCopy(item));
        }
    }
    
    @Override
    public ItemStack[] getMatrix() {
        final List<net.minecraft.world.item.ItemStack> matrix = this.getMatrixInventory().getContents();
        return this.asCraftMirror(matrix);
    }
    
    @Override
    public ItemStack getResult() {
        final net.minecraft.world.item.ItemStack item = this.getResultInventory().getItem(0);
        if (!item.isEmpty()) {
            return CraftItemStack.asCraftMirror(item);
        }
        return null;
    }
    
    @Override
    public void setMatrix(final ItemStack[] contents) {
        Preconditions.checkArgument(contents.length <= this.getMatrixInventory().getContainerSize(), "Invalid inventory size (%s); expected %s or less", contents.length, this.getMatrixInventory().getContainerSize());
        for (int i = 0; i < this.getMatrixInventory().getContainerSize(); ++i) {
            if (i < contents.length) {
                this.getMatrixInventory().setItem(i, CraftItemStack.asNMSCopy(contents[i]));
            }
            else {
                this.getMatrixInventory().setItem(i, net.minecraft.world.item.ItemStack.EMPTY);
            }
        }
    }
    
    @Override
    public void setResult(final ItemStack item) {
        final List<net.minecraft.world.item.ItemStack> contents = this.getResultInventory().getContents();
        contents.set(0, CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public Recipe getRecipe() {
        final RecipeHolder<?> recipe = this.getMatrixInventory().getCurrentRecipe();
        return (recipe == null) ? null : recipe.toBukkitRecipe();
    }
}
