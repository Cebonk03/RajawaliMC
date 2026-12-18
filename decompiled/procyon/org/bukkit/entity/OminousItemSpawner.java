// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;

public interface OminousItemSpawner extends Entity
{
    @NotNull
    ItemStack getItem();
    
    void setItem(@Nullable final ItemStack p0);
    
    long getSpawnItemAfterTicks();
    
    void setSpawnItemAfterTicks(final long p0);
}
