// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1906
{
    private static final int VERSION = 1906;
    
    public static void register() {
        V1458.namedInventory(1906, "minecraft:barrel");
        V1458.namedInventory(1906, "minecraft:smoker");
        V1458.namedInventory(1906, "minecraft:blast_furnace");
        MCTypeRegistry.TILE_ENTITY.addWalker(1906, "minecraft:lectern", new DataWalkerItems(new String[] { "Book" }));
    }
    
    private V1906() {
    }
}
