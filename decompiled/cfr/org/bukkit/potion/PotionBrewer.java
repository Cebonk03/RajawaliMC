/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.potion;

import io.papermc.paper.potion.PotionMix;
import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.NamespacedKey;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;
import org.jetbrains.annotations.NotNull;

public interface PotionBrewer {
    public void addPotionMix(@NotNull PotionMix var1);

    public void removePotionMix(@NotNull NamespacedKey var1);

    public void resetPotionMixes();

    @Deprecated(forRemoval=true, since="1.20.5")
    @NotNull
    default public PotionEffect createEffect(@NotNull PotionEffectType potion, int duration, int amplifier) {
        return potion.createEffect(duration, amplifier);
    }

    @Deprecated(since="1.6.2", forRemoval=true)
    @NotNull
    default public Collection<PotionEffect> getEffectsFromDamage(int damage) {
        return new ArrayList<PotionEffect>();
    }

    @Deprecated(since="1.20.2", forRemoval=true)
    @NotNull
    public Collection<PotionEffect> getEffects(@NotNull PotionType var1, boolean var2, boolean var3);
}

