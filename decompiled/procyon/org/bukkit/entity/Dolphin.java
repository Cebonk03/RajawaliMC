// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface Dolphin extends Ageable, WaterMob
{
    int getMoistness();
    
    void setMoistness(final int p0);
    
    void setHasFish(final boolean p0);
    
    boolean hasFish();
    
    @Nullable
    Location getTreasureLocation();
    
    void setTreasureLocation(@Nullable final Location p0);
}
