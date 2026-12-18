/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class TrimMaterialKeys {
    public static final TypedKey<TrimMaterial> AMETHYST = TrimMaterialKeys.create(Key.key("amethyst"));
    public static final TypedKey<TrimMaterial> COPPER = TrimMaterialKeys.create(Key.key("copper"));
    public static final TypedKey<TrimMaterial> DIAMOND = TrimMaterialKeys.create(Key.key("diamond"));
    public static final TypedKey<TrimMaterial> EMERALD = TrimMaterialKeys.create(Key.key("emerald"));
    public static final TypedKey<TrimMaterial> GOLD = TrimMaterialKeys.create(Key.key("gold"));
    public static final TypedKey<TrimMaterial> IRON = TrimMaterialKeys.create(Key.key("iron"));
    public static final TypedKey<TrimMaterial> LAPIS = TrimMaterialKeys.create(Key.key("lapis"));
    public static final TypedKey<TrimMaterial> NETHERITE = TrimMaterialKeys.create(Key.key("netherite"));
    public static final TypedKey<TrimMaterial> QUARTZ = TrimMaterialKeys.create(Key.key("quartz"));
    public static final TypedKey<TrimMaterial> REDSTONE = TrimMaterialKeys.create(Key.key("redstone"));
    public static final TypedKey<TrimMaterial> RESIN = TrimMaterialKeys.create(Key.key("resin"));
    private static transient /* synthetic */ String mmpxKZktTT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TrimMaterialKeys() {
    }

    public static TypedKey<TrimMaterial> create(Key key) {
        return TypedKey.create(RegistryKey.TRIM_MATERIAL, key);
    }
}

