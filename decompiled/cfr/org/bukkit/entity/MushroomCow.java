/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.entity.Shearable;
import io.papermc.paper.potion.SuspiciousEffectEntry;
import java.util.List;
import org.bukkit.entity.AbstractCow;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface MushroomCow
extends AbstractCow,
Shearable {
    public boolean hasEffectsForNextStew();

    @NotNull
    public List<PotionEffect> getEffectsForNextStew();

    @Deprecated(forRemoval=true, since="1.20.2")
    public boolean addEffectToNextStew(@NotNull PotionEffect var1, boolean var2);

    public boolean addEffectToNextStew(@NotNull SuspiciousEffectEntry var1, boolean var2);

    public boolean removeEffectFromNextStew(@NotNull PotionEffectType var1);

    public boolean hasEffectForNextStew(@NotNull PotionEffectType var1);

    public void clearEffectsForNextStew();

    @NotNull
    public Variant getVariant();

    public void setVariant(@NotNull Variant var1);

    @Deprecated(forRemoval=true, since="1.20.2")
    @Contract(value="-> fail")
    default public int getStewEffectDuration() {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #getStewEffects");
    }

    @Deprecated(forRemoval=true, since="1.20.2")
    @Contract(value="_ -> fail")
    default public void setStewEffectDuration(int duration) {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #setStewEffects");
    }

    @Deprecated(forRemoval=true, since="1.20.2")
    @Contract(value="-> fail")
    default public PotionEffectType getStewEffectType() {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #getStewEffects");
    }

    @Deprecated(forRemoval=true, since="1.20.2")
    @Contract(value="_ -> fail")
    default public void setStewEffect(@Nullable PotionEffectType type) {
        throw new UnsupportedOperationException("Mushroom cows can now hold multiple effects. Use #setStewEffects");
    }

    public @NotNull @Unmodifiable List<SuspiciousEffectEntry> getStewEffects();

    public void setStewEffects(@NotNull List<SuspiciousEffectEntry> var1);

    public static enum Variant {
        RED,
        BROWN;

    }
}

