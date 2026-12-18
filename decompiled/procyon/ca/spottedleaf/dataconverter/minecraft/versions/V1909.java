// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1909
{
    private static final int VERSION = 1909;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(1909, "minecraft:jigsaw", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.FLAT_BLOCK_STATE, new String[] { "final_state" }));
    }
    
    private V1909() {
    }
}
