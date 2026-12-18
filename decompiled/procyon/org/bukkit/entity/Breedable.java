// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Breedable extends Ageable
{
    void setAgeLock(final boolean p0);
    
    boolean getAgeLock();
    
    boolean canBreed();
    
    void setBreed(final boolean p0);
}
