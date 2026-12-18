/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import io.papermc.paper.registry.RegistryKey;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.util.OldEnum;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public interface Fluid
extends OldEnum<Fluid>,
Keyed {
    public static final Fluid EMPTY = Fluid.getFluid("empty");
    public static final Fluid FLOWING_LAVA = Fluid.getFluid("flowing_lava");
    public static final Fluid FLOWING_WATER = Fluid.getFluid("flowing_water");
    public static final Fluid LAVA = Fluid.getFluid("lava");
    public static final Fluid WATER = Fluid.getFluid("water");

    @NotNull
    private static Fluid getFluid(@NotNull String key) {
        return Registry.FLUID.getOrThrow(NamespacedKey.minecraft(key));
    }

    @Deprecated(since="1.21.3", forRemoval=true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion="1.22")
    public static Fluid valueOf(@NotNull String name) {
        Fluid fluid = Bukkit.getUnsafe().get(RegistryKey.FLUID, NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
        Preconditions.checkArgument(fluid != null, "No fluid found with the name %s", (Object)name);
        return fluid;
    }

    @Deprecated(since="1.21.3", forRemoval=true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion="1.22")
    public static Fluid[] values() {
        return Lists.newArrayList(Registry.FLUID).toArray(new Fluid[0]);
    }
}

