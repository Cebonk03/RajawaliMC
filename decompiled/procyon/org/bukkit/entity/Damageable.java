// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.jetbrains.annotations.NotNull;
import org.bukkit.damage.DamageSource;
import org.jetbrains.annotations.Nullable;

public interface Damageable extends Entity
{
    void damage(final double p0);
    
    void damage(final double p0, @Nullable final Entity p1);
    
    void damage(final double p0, @NotNull final DamageSource p1);
    
    double getHealth();
    
    void setHealth(final double p0);
    
    default void heal(final double amount) {
        this.heal(amount, EntityRegainHealthEvent.RegainReason.CUSTOM);
    }
    
    void heal(final double p0, @NotNull final EntityRegainHealthEvent.RegainReason p1);
    
    double getAbsorptionAmount();
    
    void setAbsorptionAmount(final double p0);
    
    @Deprecated(since = "1.11")
    double getMaxHealth();
    
    @Deprecated(since = "1.11")
    void setMaxHealth(final double p0);
    
    @Deprecated(since = "1.11")
    void resetMaxHealth();
}
