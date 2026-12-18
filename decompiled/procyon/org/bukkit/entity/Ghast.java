// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Ghast extends Flying, Enemy
{
    boolean isCharging();
    
    void setCharging(final boolean p0);
    
    int getExplosionPower();
    
    void setExplosionPower(final int p0);
}
