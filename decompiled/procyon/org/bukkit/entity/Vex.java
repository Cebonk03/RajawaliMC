// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;

public interface Vex extends Monster
{
    boolean isCharging();
    
    void setCharging(final boolean p0);
    
    @Nullable
    Location getBound();
    
    void setBound(@Nullable final Location p0);
    
    @Deprecated
    int getLifeTicks();
    
    @Deprecated
    void setLifeTicks(final int p0);
    
    @Deprecated
    boolean hasLimitedLife();
    
    @Nullable
    Mob getSummoner();
    
    void setSummoner(@Nullable final Mob p0);
    
    boolean hasLimitedLifetime();
    
    void setLimitedLifetime(final boolean p0);
    
    int getLimitedLifetimeTicks();
    
    void setLimitedLifetimeTicks(final int p0);
}
