// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;

record SingleRecipeInput(ItemStack item) implements RecipeInput {
    @Override
    public ItemStack getItem(final int index) {
        if (index != 0) {
            throw new IllegalArgumentException("No item for index " + index);
        }
        return this.item;
    }
    
    @Override
    public int size() {
        return 1;
    }
}
