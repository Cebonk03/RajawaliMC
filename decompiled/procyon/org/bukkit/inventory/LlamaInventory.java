// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;

public interface LlamaInventory extends SaddledHorseInventory
{
    @Nullable
    ItemStack getDecor();
    
    void setDecor(@Nullable final ItemStack p0);
}
