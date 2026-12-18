// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure.placement;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.serialization.MapCodec;

public interface StructurePlacementType<SP extends StructurePlacement>
{
    public static final StructurePlacementType<RandomSpreadStructurePlacement> RANDOM_SPREAD = register("random_spread", RandomSpreadStructurePlacement.CODEC);
    public static final StructurePlacementType<ConcentricRingsStructurePlacement> CONCENTRIC_RINGS = register("concentric_rings", ConcentricRingsStructurePlacement.CODEC);
    
    MapCodec<SP> codec();
    
    default <SP extends StructurePlacement> StructurePlacementType<SP> register(final String name, final MapCodec<SP> codec) {
        return Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, name, () -> codec);
    }
}
