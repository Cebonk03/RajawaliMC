/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import io.papermc.paper.potion.SuspiciousEffectEntry;
import java.util.List;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

public interface SuspiciousStewMeta
extends ItemMeta {
    public boolean hasCustomEffects();

    @NotNull
    public List<PotionEffect> getCustomEffects();

    @Deprecated
    public boolean addCustomEffect(@NotNull PotionEffect var1, boolean var2);

    public boolean addCustomEffect(@NotNull SuspiciousEffectEntry var1, boolean var2);

    public boolean removeCustomEffect(@NotNull PotionEffectType var1);

    public boolean hasCustomEffect(@NotNull PotionEffectType var1);

    public boolean clearCustomEffects();

    @Override
    public SuspiciousStewMeta clone();
}

