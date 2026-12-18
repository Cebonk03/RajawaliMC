// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.material.Fluid;

public final class FluidTags
{
    public static final TagKey<Fluid> WATER;
    public static final TagKey<Fluid> LAVA;
    
    private FluidTags() {
    }
    
    private static TagKey<Fluid> create(final String name) {
        return TagKey.create((ResourceKey<? extends Registry<Fluid>>)Registries.FLUID, Identifier.withDefaultNamespace(name));
    }
    
    static {
        WATER = create("water");
        LAVA = create("lava");
    }
}
