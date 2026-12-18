/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.potion;

import io.papermc.paper.potion.SuspiciousEffectEntryImpl;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
public sealed interface SuspiciousEffectEntry
permits SuspiciousEffectEntryImpl {
    public PotionEffectType effect();

    public int duration();

    @Contract(value="_, _ -> new", pure=true)
    public static SuspiciousEffectEntry create(PotionEffectType effectType, int duration) {
        return new SuspiciousEffectEntryImpl(effectType, duration);
    }
}

