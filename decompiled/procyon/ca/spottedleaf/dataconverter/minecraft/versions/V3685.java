// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3685
{
    private static final int VERSION = 3685;
    
    private static String getType(final MapType arrow) {
        return "minecraft:empty".equals(arrow.getString("Potion", "minecraft:empty")) ? "minecraft:arrow" : "minecraft:tipped_arrow";
    }
    
    private static MapType createItem(final TypeUtil<?> util, final String id, final int count) {
        final MapType ret = util.createEmptyMap();
        ret.setString("id", id);
        ret.setInt("Count", count);
        return ret;
    }
    
    private static void registerArrowEntity(final String id) {
        MCTypeRegistry.ENTITY.addWalker(3685, id, new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.BLOCK_STATE, new String[] { "inBlockState" }));
        MCTypeRegistry.ENTITY.addWalker(3685, id, new DataWalkerItems(new String[] { "item" }));
    }
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:trident", new DataConverter<MapType, MapType>(3685) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                RenameHelper.renameSingle(data, "Trident", "item");
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:arrow", new DataConverter<MapType, MapType>(3685) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.setMap("item", V3685.createItem(data.getTypeUtil(), V3685.getType(data), 1));
                return null;
            }
        });
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:spectral_arrow", new DataConverter<MapType, MapType>(3685) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.setMap("item", V3685.createItem(data.getTypeUtil(), "minecraft:spectral_arrow", 1));
                return null;
            }
        });
        registerArrowEntity("minecraft:trident");
        registerArrowEntity("minecraft:spectral_arrow");
        registerArrowEntity("minecraft:arrow");
    }
    
    private V3685() {
    }
}
