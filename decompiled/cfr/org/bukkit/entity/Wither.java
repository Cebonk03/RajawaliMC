/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import com.destroystokyo.paper.entity.RangedEntity;
import org.bukkit.entity.Boss;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Wither
extends Monster,
Boss,
RangedEntity {
    @Override
    public void setTarget(@Nullable LivingEntity var1);

    public void setTarget(@NotNull Head var1, @Nullable LivingEntity var2);

    @Nullable
    public LivingEntity getTarget(@NotNull Head var1);

    @Deprecated(forRemoval=true)
    public int getInvulnerabilityTicks();

    @Deprecated(forRemoval=true)
    public void setInvulnerabilityTicks(int var1);

    public boolean isCharged();

    public int getInvulnerableTicks();

    public void setInvulnerableTicks(int var1);

    public boolean canTravelThroughPortals();

    public void setCanTravelThroughPortals(boolean var1);

    public void enterInvulnerabilityPhase();

    public static enum Head {
        CENTER,
        LEFT,
        RIGHT;

    }
}

