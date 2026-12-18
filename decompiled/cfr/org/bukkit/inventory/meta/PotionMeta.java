/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import java.util.List;
import org.bukkit.Color;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface PotionMeta
extends ItemMeta {
    @Deprecated(since="1.20.6", forRemoval=true)
    public void setBasePotionData(@Nullable PotionData var1);

    @Deprecated(since="1.20.6", forRemoval=true)
    @Nullable
    public PotionData getBasePotionData();

    public void setBasePotionType(@Nullable PotionType var1);

    @Nullable
    public PotionType getBasePotionType();

    public boolean hasBasePotionType();

    public boolean hasCustomEffects();

    @NotNull
    public List<PotionEffect> getCustomEffects();

    @NotNull
    public @Unmodifiable List<PotionEffect> getAllEffects();

    public boolean addCustomEffect(@NotNull PotionEffect var1, boolean var2);

    public boolean removeCustomEffect(@NotNull PotionEffectType var1);

    public boolean hasCustomEffect(@NotNull PotionEffectType var1);

    @Deprecated(since="1.9")
    public boolean setMainEffect(@NotNull PotionEffectType var1);

    public boolean clearCustomEffects();

    public boolean hasColor();

    @Nullable
    public Color getColor();

    public void setColor(@Nullable Color var1);

    @NotNull
    public Color computeEffectiveColor();

    @Override
    @Deprecated(forRemoval=true, since="1.21.4")
    default public boolean hasCustomName() {
        return this.hasCustomPotionName();
    }

    @Deprecated(forRemoval=true, since="1.21.4")
    @Nullable
    default public String getCustomName() {
        return this.getCustomPotionName();
    }

    @Deprecated(forRemoval=true, since="1.21.4")
    default public void setCustomName(@Nullable String name) {
        this.setCustomPotionName(name);
    }

    public boolean hasCustomPotionName();

    @Nullable
    public String getCustomPotionName();

    public void setCustomPotionName(@Nullable String var1);

    @Override
    public PotionMeta clone();
}

