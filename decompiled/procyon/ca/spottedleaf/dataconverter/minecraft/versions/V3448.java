// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerListPaths;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3448
{
    private static final int VERSION = 3448;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(3448, "minecraft:decorated_pot", new DataWalkerListPaths<Object, Object>(MCTypeRegistry.ITEM_NAME, new String[] { "sherds" }));
        MCTypeRegistry.TILE_ENTITY.addWalker(3448, "minecraft:decorated_pot", new DataWalkerItems(new String[] { "item" }));
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:decorated_pot", new DataConverter<MapType, MapType>(3448) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                RenameHelper.renameSingle(data, "shards", "sherds");
                return null;
            }
        });
    }
    
    private V3448() {
    }
}
