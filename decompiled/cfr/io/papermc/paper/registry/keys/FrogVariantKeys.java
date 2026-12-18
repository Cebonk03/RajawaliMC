/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Frog;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class FrogVariantKeys {
    public static final TypedKey<Frog.Variant> COLD = FrogVariantKeys.create(Key.key("cold"));
    public static final TypedKey<Frog.Variant> TEMPERATE = FrogVariantKeys.create(Key.key("temperate"));
    public static final TypedKey<Frog.Variant> WARM = FrogVariantKeys.create(Key.key("warm"));
    private static transient /* synthetic */ String rgClrVSBRX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FrogVariantKeys() {
    }

    public static TypedKey<Frog.Variant> create(Key key) {
        return TypedKey.create(RegistryKey.FROG_VARIANT, key);
    }
}

