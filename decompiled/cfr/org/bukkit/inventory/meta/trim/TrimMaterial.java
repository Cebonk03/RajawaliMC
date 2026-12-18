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

public interface TrimMaterial
extends Keyed,
Translatable {
    public static final TrimMaterial AMETHYST = TrimMaterial.getTrimMaterial("amethyst");
    public static final TrimMaterial COPPER = TrimMaterial.getTrimMaterial("copper");
    public static final TrimMaterial DIAMOND = TrimMaterial.getTrimMaterial("diamond");
    public static final TrimMaterial EMERALD = TrimMaterial.getTrimMaterial("emerald");
    public static final TrimMaterial GOLD = TrimMaterial.getTrimMaterial("gold");
    public static final TrimMaterial IRON = TrimMaterial.getTrimMaterial("iron");
    public static final TrimMaterial LAPIS = TrimMaterial.getTrimMaterial("lapis");
    public static final TrimMaterial NETHERITE = TrimMaterial.getTrimMaterial("netherite");
    public static final TrimMaterial QUARTZ = TrimMaterial.getTrimMaterial("quartz");
    public static final TrimMaterial REDSTONE = TrimMaterial.getTrimMaterial("redstone");
    public static final TrimMaterial RESIN = TrimMaterial.getTrimMaterial("resin");

    @NotNull
    private static TrimMaterial getTrimMaterial(@NotNull String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.TRIM_MATERIAL).getOrThrow(NamespacedKey.minecraft(key));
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

