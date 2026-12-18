// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;
import java.util.List;

public interface Merchant
{
    @NotNull
    List<MerchantRecipe> getRecipes();
    
    void setRecipes(@NotNull final List<MerchantRecipe> p0);
    
    @NotNull
    MerchantRecipe getRecipe(final int p0) throws IndexOutOfBoundsException;
    
    void setRecipe(final int p0, @NotNull final MerchantRecipe p1) throws IndexOutOfBoundsException;
    
    int getRecipeCount();
    
    boolean isTrading();
    
    @Nullable
    HumanEntity getTrader();
}
