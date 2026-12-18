// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3204
{
    private static final int VERSION = 3204;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(3204, "minecraft:chiseled_bookshelf", new DataWalkerItemLists(new String[] { "Items" }));
    }
    
    private V3204() {
    }
}
