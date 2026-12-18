// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;

public interface ThrowableProjectile extends Projectile
{
    @NotNull
    ItemStack getItem();
    
    void setItem(@NotNull final ItemStack p0);
}
