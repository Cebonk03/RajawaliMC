/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Chicken;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class ChickenVariantKeys {
    public static final TypedKey<Chicken.Variant> COLD = ChickenVariantKeys.create(Key.key("cold"));
    public static final TypedKey<Chicken.Variant> TEMPERATE = ChickenVariantKeys.create(Key.key("temperate"));
    public static final TypedKey<Chicken.Variant> WARM = ChickenVariantKeys.create(Key.key("warm"));
    private static transient /* synthetic */ String zdfpMDXduU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ChickenVariantKeys() {
    }

    public static TypedKey<Chicken.Variant> create(Key key) {
        return TypedKey.create(RegistryKey.CHICKEN_VARIANT, key);
    }
}

