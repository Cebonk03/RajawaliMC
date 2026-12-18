// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface SaddledMountInventory extends MountInventory
{
    ItemStack getSaddle();
    
    void setSaddle(final ItemStack p0);
}
