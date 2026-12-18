// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import com.google.common.collect.Lists;
import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import java.util.Locale;
import io.papermc.paper.registry.RegistryKey;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.OldEnum;

public interface Fluid extends OldEnum<Fluid>, Keyed
{
    public static final Fluid EMPTY = getFluid("empty");
    public static final Fluid FLOWING_LAVA = getFluid("flowing_lava");
    public static final Fluid FLOWING_WATER = getFluid("flowing_water");
    public static final Fluid LAVA = getFluid("lava");
    public static final Fluid WATER = getFluid("water");
    
    @NotNull
    default Fluid getFluid(@NotNull final String key) {
        return Registry.FLUID.getOrThrow(NamespacedKey.minecraft(key));
    }
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    default Fluid valueOf(@NotNull final String name) {
        final Fluid fluid = Bukkit.getUnsafe().get(RegistryKey.FLUID, NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
        Preconditions.checkArgument(fluid != null, "No fluid found with the name %s", name);
        return fluid;
    }
    
    @Deprecated(since = "1.21.3", forRemoval = true)
    @NotNull
    @ApiStatus.ScheduledForRemoval(inVersion = "1.22")
    default Fluid[] values() {
        return Lists.newArrayList((Iterable<?>)Registry.FLUID).toArray(new Fluid[0]);
    }
}
