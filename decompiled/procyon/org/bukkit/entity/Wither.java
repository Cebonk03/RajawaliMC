// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import com.destroystokyo.paper.entity.RangedEntity;

public interface Wither extends Monster, Boss, RangedEntity
{
    void setTarget(@Nullable final LivingEntity p0);
    
    void setTarget(@NotNull final Head p0, @Nullable final LivingEntity p1);
    
    @Nullable
    LivingEntity getTarget(@NotNull final Head p0);
    
    @Deprecated(forRemoval = true)
    int getInvulnerabilityTicks();
    
    @Deprecated(forRemoval = true)
    void setInvulnerabilityTicks(final int p0);
    
    boolean isCharged();
    
    int getInvulnerableTicks();
    
    void setInvulnerableTicks(final int p0);
    
    boolean canTravelThroughPortals();
    
    void setCanTravelThroughPortals(final boolean p0);
    
    void enterInvulnerabilityPhase();
    
    public enum Head
    {
        CENTER, 
        LEFT, 
        RIGHT;
    }
}
