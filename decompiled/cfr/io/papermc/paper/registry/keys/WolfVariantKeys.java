/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Wolf;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class WolfVariantKeys {
    public static final TypedKey<Wolf.Variant> ASHEN = WolfVariantKeys.create(Key.key("ashen"));
    public static final TypedKey<Wolf.Variant> BLACK = WolfVariantKeys.create(Key.key("black"));
    public static final TypedKey<Wolf.Variant> CHESTNUT = WolfVariantKeys.create(Key.key("chestnut"));
    public static final TypedKey<Wolf.Variant> PALE = WolfVariantKeys.create(Key.key("pale"));
    public static final TypedKey<Wolf.Variant> RUSTY = WolfVariantKeys.create(Key.key("rusty"));
    public static final TypedKey<Wolf.Variant> SNOWY = WolfVariantKeys.create(Key.key("snowy"));
    public static final TypedKey<Wolf.Variant> SPOTTED = WolfVariantKeys.create(Key.key("spotted"));
    public static final TypedKey<Wolf.Variant> STRIPED = WolfVariantKeys.create(Key.key("striped"));
    public static final TypedKey<Wolf.Variant> WOODS = WolfVariantKeys.create(Key.key("woods"));
    private static transient /* synthetic */ String dbQULaWbPP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private WolfVariantKeys() {
    }

    public static TypedKey<Wolf.Variant> create(Key key) {
        return TypedKey.create(RegistryKey.WOLF_VARIANT, key);
    }
}

