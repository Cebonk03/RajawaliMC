// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity.minecart;

import org.bukkit.entity.Minecart;

public interface PoweredMinecart extends Minecart
{
    int getFuel();
    
    void setFuel(final int p0);
    
    double getPushX();
    
    double getPushZ();
    
    void setPushX(final double p0);
    
    void setPushZ(final double p0);
}
