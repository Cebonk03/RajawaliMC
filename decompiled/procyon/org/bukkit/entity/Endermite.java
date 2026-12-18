// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

public interface Endermite extends Monster
{
    @Deprecated(since = "1.17", forRemoval = true)
    boolean isPlayerSpawned();
    
    @Deprecated(since = "1.17", forRemoval = true)
    void setPlayerSpawned(final boolean p0);
    
    void setLifetimeTicks(final int p0);
    
    int getLifetimeTicks();
}
