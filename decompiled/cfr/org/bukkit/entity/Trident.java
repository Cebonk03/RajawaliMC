/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.ThrowableProjectile;

public interface Trident
extends AbstractArrow,
ThrowableProjectile {
    public boolean hasGlint();

    public void setGlint(boolean var1);

    public int getLoyaltyLevel();

    public void setLoyaltyLevel(int var1);

    public boolean hasDealtDamage();

    public void setHasDealtDamage(boolean var1);

    @Override
    public void setDamage(double var1);

    @Override
    public double getDamage();
}

