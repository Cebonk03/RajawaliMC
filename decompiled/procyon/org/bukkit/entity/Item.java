// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import io.papermc.paper.entity.Frictional;

public interface Item extends Entity, Frictional
{
    @NotNull
    ItemStack getItemStack();
    
    void setItemStack(@NotNull final ItemStack p0);
    
    int getPickupDelay();
    
    void setPickupDelay(final int p0);
    
    void setUnlimitedLifetime(final boolean p0);
    
    boolean isUnlimitedLifetime();
    
    void setOwner(@Nullable final UUID p0);
    
    @Nullable
    UUID getOwner();
    
    void setThrower(@Nullable final UUID p0);
    
    @Nullable
    UUID getThrower();
    
    boolean canMobPickup();
    
    void setCanMobPickup(final boolean p0);
    
    boolean canPlayerPickup();
    
    void setCanPlayerPickup(final boolean p0);
    
    boolean willAge();
    
    void setWillAge(final boolean p0);
    
    int getHealth();
    
    void setHealth(final int p0);
}
