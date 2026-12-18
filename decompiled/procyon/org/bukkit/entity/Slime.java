// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Slime extends Mob, Enemy
{
    int getSize();
    
    void setSize(final int p0);
    
    boolean canWander();
    
    void setWander(final boolean p0);
}
