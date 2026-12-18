/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Pig;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class PigVariantKeys {
    public static final TypedKey<Pig.Variant> COLD = PigVariantKeys.create(Key.key("cold"));
    public static final TypedKey<Pig.Variant> TEMPERATE = PigVariantKeys.create(Key.key("temperate"));
    public static final TypedKey<Pig.Variant> WARM = PigVariantKeys.create(Key.key("warm"));
    private static transient /* synthetic */ String jIdvHZYaPI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PigVariantKeys() {
    }

    public static TypedKey<Pig.Variant> create(Key key) {
        return TypedKey.create(RegistryKey.PIG_VARIANT, key);
    }
}

