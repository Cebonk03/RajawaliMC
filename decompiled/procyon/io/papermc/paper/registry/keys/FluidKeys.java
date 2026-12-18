// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Fluid;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class FluidKeys
{
    public static final TypedKey<Fluid> EMPTY;
    public static final TypedKey<Fluid> FLOWING_LAVA;
    public static final TypedKey<Fluid> FLOWING_WATER;
    public static final TypedKey<Fluid> LAVA;
    public static final TypedKey<Fluid> WATER;
    
    private FluidKeys() {
    }
    
    private static TypedKey<Fluid> create(final Key key) {
        return TypedKey.create(RegistryKey.FLUID, key);
    }
    
    static {
        EMPTY = create(Key.key("empty"));
        FLOWING_LAVA = create(Key.key("flowing_lava"));
        FLOWING_WATER = create(Key.key("flowing_water"));
        LAVA = create(Key.key("lava"));
        WATER = create(Key.key("water"));
    }
}
