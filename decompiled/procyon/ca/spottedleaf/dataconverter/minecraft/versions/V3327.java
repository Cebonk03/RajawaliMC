// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerListPaths;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3327
{
    private static final int VERSION = 3327;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(3327, "minecraft:decorated_pot", new DataWalkerListPaths<Object, Object>(MCTypeRegistry.ITEM_NAME, new String[] { "shards" }));
        MCTypeRegistry.TILE_ENTITY.addWalker(3327, "minecraft:decorated_pot", new DataWalkerItems(new String[] { "item" }));
        MCTypeRegistry.TILE_ENTITY.addWalker(3327, "minecraft:suspicious_sand", new DataWalkerItems(new String[] { "item" }));
    }
    
    private V3327() {
    }
}
