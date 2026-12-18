// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;

public interface CraftingInventory extends Inventory
{
    @Nullable
    ItemStack getResult();
    
    @Nullable
    ItemStack[] getMatrix();
    
    void setResult(@Nullable final ItemStack p0);
    
    void setMatrix(@Nullable final ItemStack[] p0);
    
    @Nullable
    Recipe getRecipe();
}
