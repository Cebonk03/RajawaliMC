// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Ageable extends Creature
{
    int getAge();
    
    void setAge(final int p0);
    
    @Deprecated(since = "1.16.2")
    void setAgeLock(final boolean p0);
    
    @Deprecated(since = "1.16.2")
    boolean getAgeLock();
    
    void setBaby();
    
    void setAdult();
    
    boolean isAdult();
    
    @Deprecated(since = "1.16.2")
    boolean canBreed();
    
    @Deprecated(since = "1.16.2")
    void setBreed(final boolean p0);
}
