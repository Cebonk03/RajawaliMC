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

public final class V3938
{
    private static final int VERSION = 3938;
    
    private static void registerArrow(final String id) {
        MCTypeRegistry.ENTITY.addWalker(3938, id, new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.BLOCK_STATE, new String[] { "inBlockState" }));
        MCTypeRegistry.ENTITY.addWalker(3938, id, new DataWalkerItems(new String[] { "item", "weapon" }));
    }
    
    public static void register() {
        registerArrow("minecraft:spectral_arrow");
        registerArrow("minecraft:arrow");
    }
    
    private V3938() {
    }
}
