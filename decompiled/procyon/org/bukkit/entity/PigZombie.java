// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Contract;

public interface PigZombie extends Zombie
{
    int getAnger();
    
    void setAnger(final int p0);
    
    void setAngry(final boolean p0);
    
    boolean isAngry();
    
    @Contract("-> false")
    boolean isConverting();
    
    @Contract("-> fail")
    int getConversionTime();
    
    @Contract("_ -> fail")
    void setConversionTime(final int p0);
}
