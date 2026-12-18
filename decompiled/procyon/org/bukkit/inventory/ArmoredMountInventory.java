// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ArmoredMountInventory extends MountInventory
{
    ItemStack getArmor();
    
    void setArmor(final ItemStack p0);
}
