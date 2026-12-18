// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerListPaths;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4302
{
    private static final int VERSION = 4302;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(4302, "minecraft:test_instance_block", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, new String[] { "data" }));
        MCTypeRegistry.TILE_ENTITY.addWalker(4302, "minecraft:test_instance_block", new DataWalkerListPaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, new String[] { "errors" }));
    }
    
    private V4302() {
    }
}
