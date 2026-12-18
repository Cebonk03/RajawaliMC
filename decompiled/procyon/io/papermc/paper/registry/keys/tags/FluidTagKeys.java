// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.keys.tags;

import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import org.bukkit.Fluid;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.annotation.GeneratedClass;
import org.jspecify.annotations.NullMarked;

@NullMarked
@GeneratedClass
public final class FluidTagKeys
{
    public static final TagKey<Fluid> LAVA;
    public static final TagKey<Fluid> WATER;
    
    private FluidTagKeys() {
    }
    
    public static TagKey<Fluid> create(final Key key) {
        return TagKey.create(RegistryKey.FLUID, key);
    }
    
    static {
        LAVA = create(Key.key("lava"));
        WATER = create(Key.key("water"));
    }
}
