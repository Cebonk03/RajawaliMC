/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Cow;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class CowVariantKeys {
    public static final TypedKey<Cow.Variant> COLD = CowVariantKeys.create(Key.key("cold"));
    public static final TypedKey<Cow.Variant> TEMPERATE = CowVariantKeys.create(Key.key("temperate"));
    public static final TypedKey<Cow.Variant> WARM = CowVariantKeys.create(Key.key("warm"));
    private static transient /* synthetic */ String INhEAVLTsa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CowVariantKeys() {
    }

    public static TypedKey<Cow.Variant> create(Key key) {
        return TypedKey.create(RegistryKey.COW_VARIANT, key);
    }
}

