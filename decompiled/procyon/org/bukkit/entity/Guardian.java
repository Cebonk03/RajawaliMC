// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Guardian extends Monster
{
    boolean setLaser(final boolean p0);
    
    boolean hasLaser();
    
    int getLaserDuration();
    
    void setLaserTicks(final int p0);
    
    int getLaserTicks();
    
    @Deprecated(since = "1.10.2")
    boolean isElder();
    
    @Deprecated(since = "1.10.2")
    void setElder(final boolean p0);
    
    boolean isMoving();
}
