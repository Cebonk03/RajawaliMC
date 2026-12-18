// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface PiglinAbstract extends Monster, Ageable
{
    boolean isImmuneToZombification();
    
    void setImmuneToZombification(final boolean p0);
    
    int getConversionTime();
    
    void setConversionTime(final int p0);
    
    boolean isConverting();
    
    @Deprecated(since = "1.16.2")
    boolean isBaby();
    
    @Deprecated(since = "1.16.2")
    void setBaby(final boolean p0);
}
