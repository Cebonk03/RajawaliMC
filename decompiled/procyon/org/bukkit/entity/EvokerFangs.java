// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.Nullable;

public interface EvokerFangs extends Entity
{
    @Nullable
    LivingEntity getOwner();
    
    void setOwner(@Nullable final LivingEntity p0);
    
    int getAttackDelay();
    
    void setAttackDelay(final int p0);
}
