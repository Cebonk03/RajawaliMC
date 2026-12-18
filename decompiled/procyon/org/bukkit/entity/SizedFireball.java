// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;

public interface SizedFireball extends Fireball
{
    @NotNull
    ItemStack getDisplayItem();
    
    void setDisplayItem(@NotNull final ItemStack p0);
}
