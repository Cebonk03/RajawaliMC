/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.trim;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Translatable;
import org.jetbrains.annotations.NotNull;

public interface TrimPattern
extends Keyed,
Translatable {
    public static final TrimPattern BOLT = TrimPattern.getTrimPattern("bolt");
    public static final TrimPattern COAST = TrimPattern.getTrimPattern("coast");
    public static final TrimPattern DUNE = TrimPattern.getTrimPattern("dune");
    public static final TrimPattern EYE = TrimPattern.getTrimPattern("eye");
    public static final TrimPattern FLOW = TrimPattern.getTrimPattern("flow");
    public static final TrimPattern HOST = TrimPattern.getTrimPattern("host");
    public static final TrimPattern RAISER = TrimPattern.getTrimPattern("raiser");
    public static final TrimPattern RIB = TrimPattern.getTrimPattern("rib");
    public static final TrimPattern SENTRY = TrimPattern.getTrimPattern("sentry");
    public static final TrimPattern SHAPER = TrimPattern.getTrimPattern("shaper");
    public static final TrimPattern SILENCE = TrimPattern.getTrimPattern("silence");
    public static final TrimPattern SNOUT = TrimPattern.getTrimPattern("snout");
    public static final TrimPattern SPIRE = TrimPattern.getTrimPattern("spire");
    public static final TrimPattern TIDE = TrimPattern.getTrimPattern("tide");
    public static final TrimPattern VEX = TrimPattern.getTrimPattern("vex");
    public static final TrimPattern WARD = TrimPattern.getTrimPattern("ward");
    public static final TrimPattern WAYFINDER = TrimPattern.getTrimPattern("wayfinder");
    public static final TrimPattern WILD = TrimPattern.getTrimPattern("wild");

    @NotNull
    private static TrimPattern getTrimPattern(@NotNull String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.TRIM_PATTERN).getOrThrow(NamespacedKey.minecraft(key));
    }

    public @NotNull Component description();

    @Override
    @Deprecated(forRemoval=true)
    @NotNull
    public String getTranslationKey();

    @Override
    @Deprecated(forRemoval=true, since="1.20.4")
    public @NotNull NamespacedKey getKey();

    @Override
    @Deprecated(forRemoval=true, since="1.20.4")
    default public @NotNull Key key() {
        return Keyed.super.key();
    }
}

