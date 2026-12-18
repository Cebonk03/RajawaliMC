/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.ZombieNautilus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class ZombieNautilusVariantKeys {
    public static final TypedKey<ZombieNautilus.Variant> TEMPERATE = ZombieNautilusVariantKeys.create(Key.key("temperate"));
    public static final TypedKey<ZombieNautilus.Variant> WARM = ZombieNautilusVariantKeys.create(Key.key("warm"));
    private static transient /* synthetic */ String noOekainqM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ZombieNautilusVariantKeys() {
    }

    public static TypedKey<ZombieNautilus.Variant> create(Key key) {
        return TypedKey.create(RegistryKey.ZOMBIE_NAUTILUS_VARIANT, key);
    }
}

