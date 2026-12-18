// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4533
{
    private static final int VERSION = 4533;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(4533, "minecraft:shelf", new DataWalkerItemLists(new String[] { "Items" }));
    }
    
    private V4533() {
    }
}
