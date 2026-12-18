/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Damageable
extends Entity {
    public void damage(double var1);

    public void damage(double var1, @Nullable Entity var3);

    public void damage(double var1, @NotNull DamageSource var3);

    public double getHealth();

    public void setHealth(double var1);

    default public void heal(double amount) {
        this.heal(amount, EntityRegainHealthEvent.RegainReason.CUSTOM);
    }

    public void heal(double var1, @NotNull EntityRegainHealthEvent.RegainReason var3);

    public double getAbsorptionAmount();

    public void setAbsorptionAmount(double var1);

    @Deprecated(since="1.11")
    public double getMaxHealth();

    @Deprecated(since="1.11")
    public void setMaxHealth(double var1);

    @Deprecated(since="1.11")
    public void resetMaxHealth();
}

