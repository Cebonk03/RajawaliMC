// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.dimension;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public class BuiltinDimensionTypes
{
    public static final ResourceKey<DimensionType> OVERWORLD;
    public static final ResourceKey<DimensionType> NETHER;
    public static final ResourceKey<DimensionType> END;
    public static final ResourceKey<DimensionType> OVERWORLD_CAVES;
    
    private static ResourceKey<DimensionType> register(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<DimensionType>>)Registries.DIMENSION_TYPE, Identifier.withDefaultNamespace(name));
    }
    
    static {
        OVERWORLD = register("overworld");
        NETHER = register("the_nether");
        END = register("the_end");
        OVERWORLD_CAVES = register("overworld_caves");
    }
}
