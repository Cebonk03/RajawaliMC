// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.ItemStack;

public interface Campfire extends TileState
{
    int getSize();
    
    @Nullable
    ItemStack getItem(final int p0);
    
    void setItem(final int p0, @Nullable final ItemStack p1);
    
    int getCookTime(final int p0);
    
    void setCookTime(final int p0, final int p1);
    
    int getCookTimeTotal(final int p0);
    
    void setCookTimeTotal(final int p0, final int p1);
    
    void stopCooking();
    
    void startCooking();
    
    boolean stopCooking(final int p0);
    
    boolean startCooking(final int p0);
    
    boolean isCookingDisabled(final int p0);
}
