/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Fluid;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class FluidKeys {
    public static final TypedKey<Fluid> EMPTY = FluidKeys.create(Key.key("empty"));
    public static final TypedKey<Fluid> FLOWING_LAVA = FluidKeys.create(Key.key("flowing_lava"));
    public static final TypedKey<Fluid> FLOWING_WATER = FluidKeys.create(Key.key("flowing_water"));
    public static final TypedKey<Fluid> LAVA = FluidKeys.create(Key.key("lava"));
    public static final TypedKey<Fluid> WATER = FluidKeys.create(Key.key("water"));
    private static transient /* synthetic */ String SUVLVVRfvG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FluidKeys() {
    }

    private static TypedKey<Fluid> create(Key key) {
        return TypedKey.create(RegistryKey.FLUID, key);
    }
}

