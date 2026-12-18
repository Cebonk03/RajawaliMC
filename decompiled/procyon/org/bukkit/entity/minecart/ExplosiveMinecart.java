// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity.minecart;

import org.bukkit.entity.Explosive;
import org.bukkit.entity.Minecart;

public interface ExplosiveMinecart extends Minecart, Explosive
{
    void setFuseTicks(final int p0);
    
    int getFuseTicks();
    
    float getExplosionSpeedFactor();
    
    void setExplosionSpeedFactor(final float p0);
    
    void ignite();
    
    boolean isIgnited();
    
    void explode();
    
    void explode(final double p0);
}
