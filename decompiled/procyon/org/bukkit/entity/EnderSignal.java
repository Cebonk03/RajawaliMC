// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface EnderSignal extends Entity
{
    @Nullable
    Location getTargetLocation();
    
    void setTargetLocation(@NotNull final Location p0);
    
    void setTargetLocation(@NotNull final Location p0, final boolean p1);
    
    boolean getDropItem();
    
    void setDropItem(final boolean p0);
    
    @NotNull
    ItemStack getItem();
    
    void setItem(@Nullable final ItemStack p0);
    
    int getDespawnTimer();
    
    void setDespawnTimer(final int p0);
}
