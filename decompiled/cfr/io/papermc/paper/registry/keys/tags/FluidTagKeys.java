/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.annotation.GeneratedClass;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Fluid;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class FluidTagKeys {
    public static final TagKey<Fluid> LAVA = FluidTagKeys.create(Key.key("lava"));
    public static final TagKey<Fluid> WATER = FluidTagKeys.create(Key.key("water"));
    private static transient /* synthetic */ String oXZYARjgVR = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private FluidTagKeys() {
    }

    public static TagKey<Fluid> create(Key key) {
        return TagKey.create(RegistryKey.FLUID, key);
    }
}

