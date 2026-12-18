// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3807
{
    private static final int VERSION = 3807;
    
    public static void flattenBlockPos(final MapType data, final String path) {
        if (data == null) {
            return;
        }
        final MapType pos = data.getMap(path);
        if (pos == null) {
            return;
        }
        final Number x = pos.getNumber("X");
        final Number y = pos.getNumber("Y");
        final Number z = pos.getNumber("Z");
        if (x == null || y == null || z == null) {
            return;
        }
        data.setInts(path, new int[] { x.intValue(), y.intValue(), z.intValue() });
    }
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(3807, "minecraft:vault", (root, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root.getMap("config"), "key_item", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root.getMap("server_data"), "items_to_eject", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root.getMap("shared_data"), "display_item", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.SAVED_DATA_MAP_DATA.addStructureConverter(new DataConverter<MapType, MapType>(3807, 1) {
            @Override
            public MapType convert(final MapType root, final long sourceVersion, final long toVersion) {
                final MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                final ListType banners = data.getList("banners", ObjectType.MAP);
                if (banners == null) {
                    return null;
                }
                for (int i = 0, len = banners.size(); i < len; ++i) {
                    V3807.flattenBlockPos(banners.getMap(i), "Pos");
                }
                return null;
            }
        });
    }
    
    private V3807() {
    }
}
