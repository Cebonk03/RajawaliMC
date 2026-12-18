// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Rotation;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;

public interface ItemFrame extends Hanging
{
    @NotNull
    ItemStack getItem();
    
    void setItem(@Nullable final ItemStack p0);
    
    void setItem(@Nullable final ItemStack p0, final boolean p1);
    
    float getItemDropChance();
    
    void setItemDropChance(final float p0);
    
    @NotNull
    Rotation getRotation();
    
    void setRotation(@NotNull final Rotation p0) throws IllegalArgumentException;
    
    boolean isVisible();
    
    void setVisible(final boolean p0);
    
    boolean isFixed();
    
    void setFixed(final boolean p0);
}
