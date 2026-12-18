// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface WanderingTrader extends AbstractVillager
{
    int getDespawnDelay();
    
    void setDespawnDelay(final int p0);
    
    void setCanDrinkPotion(final boolean p0);
    
    boolean canDrinkPotion();
    
    void setCanDrinkMilk(final boolean p0);
    
    boolean canDrinkMilk();
    
    @Nullable
    Location getWanderingTowards();
    
    void setWanderingTowards(@Nullable final Location p0);
}
