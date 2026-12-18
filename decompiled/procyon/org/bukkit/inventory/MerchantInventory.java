// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface MerchantInventory extends Inventory
{
    int getSelectedRecipeIndex();
    
    @Nullable
    MerchantRecipe getSelectedRecipe();
    
    @NotNull
    Merchant getMerchant();
}
