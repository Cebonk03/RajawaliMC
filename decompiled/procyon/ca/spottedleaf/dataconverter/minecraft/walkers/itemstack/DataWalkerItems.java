// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.walkers.itemstack;

import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;

public class DataWalkerItems extends DataWalkerTypePaths<MapType, MapType>
{
    public DataWalkerItems(final String... paths) {
        super(MCTypeRegistry.ITEM_STACK, paths);
    }
}
