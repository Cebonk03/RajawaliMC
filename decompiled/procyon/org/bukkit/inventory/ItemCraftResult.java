// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import java.util.List;
import org.jetbrains.annotations.NotNull;

public interface ItemCraftResult
{
    @NotNull
    ItemStack getResult();
    
    @NotNull
    ItemStack[] getResultingMatrix();
    
    @NotNull
    List<ItemStack> getOverflowItems();
}
