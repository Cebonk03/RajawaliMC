// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Trident extends AbstractArrow, ThrowableProjectile
{
    boolean hasGlint();
    
    void setGlint(final boolean p0);
    
    int getLoyaltyLevel();
    
    void setLoyaltyLevel(final int p0);
    
    boolean hasDealtDamage();
    
    void setHasDealtDamage(final boolean p0);
    
    void setDamage(final double p0);
    
    double getDamage();
}
