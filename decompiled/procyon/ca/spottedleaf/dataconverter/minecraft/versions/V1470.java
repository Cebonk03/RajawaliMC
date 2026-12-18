// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1470
{
    private static final int VERSION = 1470;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(1470, "minecraft:trident", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.BLOCK_STATE, new String[] { "inBlockState" }));
        MCTypeRegistry.ENTITY.addWalker(1470, "minecraft:trident", new DataWalkerItems(new String[] { "Trident" }));
    }
    
    private V1470() {
    }
}
