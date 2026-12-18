// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface Creeper extends Monster
{
    boolean isPowered();
    
    void setPowered(final boolean p0);
    
    void setMaxFuseTicks(final int p0);
    
    int getMaxFuseTicks();
    
    void setFuseTicks(final int p0);
    
    int getFuseTicks();
    
    void setExplosionRadius(final int p0);
    
    int getExplosionRadius();
    
    void explode();
    
    void ignite(@NotNull final Entity p0);
    
    void ignite();
    
    @Nullable
    Entity getIgniter();
    
    void setIgnited(final boolean p0);
    
    boolean isIgnited();
}
