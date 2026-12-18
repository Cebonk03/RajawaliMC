// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Hoglin extends Animals, Enemy
{
    boolean isImmuneToZombification();
    
    void setImmuneToZombification(final boolean p0);
    
    boolean isAbleToBeHunted();
    
    void setIsAbleToBeHunted(final boolean p0);
    
    int getConversionTime();
    
    void setConversionTime(final int p0);
    
    boolean isConverting();
}
