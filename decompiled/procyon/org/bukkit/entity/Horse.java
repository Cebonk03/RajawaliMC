// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.AbstractHorseInventory;
import org.bukkit.inventory.HorseInventory;
import org.jetbrains.annotations.NotNull;

public interface Horse extends AbstractHorse
{
    @NotNull
    Color getColor();
    
    void setColor(@NotNull final Color p0);
    
    @NotNull
    Style getStyle();
    
    void setStyle(@NotNull final Style p0);
    
    @Deprecated(since = "1.11", forRemoval = true)
    boolean isCarryingChest();
    
    @Deprecated(since = "1.11", forRemoval = true)
    void setCarryingChest(final boolean p0);
    
    @NotNull
    HorseInventory getInventory();
    
    @Deprecated(since = "1.11")
    public enum Variant
    {
        HORSE, 
        DONKEY, 
        MULE, 
        UNDEAD_HORSE, 
        SKELETON_HORSE, 
        LLAMA, 
        CAMEL;
    }
    
    public enum Color
    {
        WHITE, 
        CREAMY, 
        CHESTNUT, 
        BROWN, 
        BLACK, 
        GRAY, 
        DARK_BROWN;
    }
    
    public enum Style
    {
        NONE, 
        WHITE, 
        WHITEFIELD, 
        WHITE_DOTS, 
        BLACK_DOTS;
    }
}
