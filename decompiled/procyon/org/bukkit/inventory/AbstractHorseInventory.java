// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.Nullable;

public interface AbstractHorseInventory extends SaddledMountInventory
{
    @Nullable
    ItemStack getSaddle();
    
    void setSaddle(@Nullable final ItemStack p0);
}
