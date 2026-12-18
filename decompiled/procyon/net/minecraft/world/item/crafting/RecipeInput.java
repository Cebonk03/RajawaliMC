// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import net.minecraft.world.item.ItemStack;

public interface RecipeInput
{
    ItemStack getItem(final int p0);
    
    int size();
    
    default boolean isEmpty() {
        for (int i = 0; i < this.size(); ++i) {
            if (!this.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
