// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jspecify.annotations.NullMarked;

@NullMarked
public interface ArmoredHorseInventory extends AbstractHorseInventory, ArmoredSaddledMountInventory
{
    ItemStack getArmor();
    
    void setArmor(final ItemStack p0);
}
