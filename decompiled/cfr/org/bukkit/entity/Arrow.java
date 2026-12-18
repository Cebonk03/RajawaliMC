/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import java.util.List;
import org.bukkit.Color;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Arrow
extends AbstractArrow {
    @Deprecated(since="1.20.6", forRemoval=true)
    public void setBasePotionData(@Nullable PotionData var1);

    @Deprecated(since="1.20.6", forRemoval=true)
    @Nullable
    public PotionData getBasePotionData();

    public void setBasePotionType(@Nullable PotionType var1);

    @Nullable
    public PotionType getBasePotionType();

    @Nullable
    public Color getColor();

    public void setColor(@Nullable Color var1);

    public boolean hasCustomEffects();

    @NotNull
    public List<PotionEffect> getCustomEffects();

    public boolean addCustomEffect(@NotNull PotionEffect var1, boolean var2);

    public boolean removeCustomEffect(@NotNull PotionEffectType var1);

    public boolean hasCustomEffect(@Nullable PotionEffectType var1);

    public void clearCustomEffects();
}

