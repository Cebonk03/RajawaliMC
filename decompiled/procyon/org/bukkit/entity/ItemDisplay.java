// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;

public interface ItemDisplay extends Display
{
    @NotNull
    ItemStack getItemStack();
    
    void setItemStack(@Nullable final ItemStack p0);
    
    @NotNull
    ItemDisplayTransform getItemDisplayTransform();
    
    void setItemDisplayTransform(@NotNull final ItemDisplayTransform p0);
    
    public enum ItemDisplayTransform
    {
        NONE, 
        THIRDPERSON_LEFTHAND, 
        THIRDPERSON_RIGHTHAND, 
        FIRSTPERSON_LEFTHAND, 
        FIRSTPERSON_RIGHTHAND, 
        HEAD, 
        GUI, 
        GROUND, 
        FIXED;
    }
}
