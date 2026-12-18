// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.AbstractHorseInventory;
import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.LlamaInventory;
import org.jetbrains.annotations.NotNull;
import com.destroystokyo.paper.entity.RangedEntity;

public interface Llama extends ChestedHorse, RangedEntity
{
    @NotNull
    Color getColor();
    
    void setColor(@NotNull final Color p0);
    
    int getStrength();
    
    void setStrength(final int p0);
    
    @NotNull
    LlamaInventory getInventory();
    
    boolean inCaravan();
    
    void joinCaravan(@NotNull final Llama p0);
    
    void leaveCaravan();
    
    @Nullable
    Llama getCaravanHead();
    
    boolean hasCaravanTail();
    
    @Nullable
    Llama getCaravanTail();
    
    public enum Color
    {
        CREAMY, 
        WHITE, 
        BROWN, 
        GRAY;
    }
}
