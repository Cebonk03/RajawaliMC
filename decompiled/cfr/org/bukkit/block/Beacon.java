/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.block.LockableTileState;
import java.util.Collection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Beacon
extends LockableTileState {
    @NotNull
    public Collection<LivingEntity> getEntitiesInRange();

    public int getTier();

    @Nullable
    public PotionEffect getPrimaryEffect();

    public void setPrimaryEffect(@Nullable PotionEffectType var1);

    @Nullable
    public PotionEffect getSecondaryEffect();

    public void setSecondaryEffect(@Nullable PotionEffectType var1);

    public double getEffectRange();

    public void setEffectRange(double var1);

    public void resetEffectRange();
}

