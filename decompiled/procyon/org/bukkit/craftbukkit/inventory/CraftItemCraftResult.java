// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemCraftResult;

public final class CraftItemCraftResult implements ItemCraftResult
{
    private final ItemStack result;
    private final ItemStack[] resultMatrix;
    private final List<ItemStack> overflowItems;
    
    public CraftItemCraftResult(final ItemStack result) {
        this.result = result;
        this.resultMatrix = new ItemStack[9];
        this.overflowItems = new ArrayList<ItemStack>();
        for (int i = 0; i < this.resultMatrix.length; ++i) {
            this.resultMatrix[i] = ItemStack.empty();
        }
    }
    
    @Override
    public ItemStack getResult() {
        return this.result;
    }
    
    @Override
    public ItemStack[] getResultingMatrix() {
        return this.resultMatrix;
    }
    
    @Override
    public List<ItemStack> getOverflowItems() {
        return this.overflowItems;
    }
    
    public void setResultMatrix(final int i, final ItemStack itemStack) {
        this.resultMatrix[i] = itemStack;
    }
}
