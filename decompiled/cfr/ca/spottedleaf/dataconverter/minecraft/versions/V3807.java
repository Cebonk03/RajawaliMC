/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.WalkerUtils;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V3807 {
    private static final int VERSION = 3807;
    private static transient /* synthetic */ String XgshAULDFT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void flattenBlockPos(MapType data, String path) {
        if (data == null) {
            return;
        }
        MapType pos = data.getMap(path);
        if (pos == null) {
            return;
        }
        Number x = pos.getNumber("X");
        Number y = pos.getNumber("Y");
        Number z = pos.getNumber("Z");
        if (x == null || y == null || z == null) {
            return;
        }
        data.setInts(path, new int[]{x.intValue(), y.intValue(), z.intValue()});
    }

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(3807, "minecraft:vault", (root, fromVersion, toVersion) -> {
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root.getMap("config"), "key_item", fromVersion, toVersion);
            WalkerUtils.convertList(MCTypeRegistry.ITEM_STACK, root.getMap("server_data"), "items_to_eject", fromVersion, toVersion);
            WalkerUtils.convert(MCTypeRegistry.ITEM_STACK, root.getMap("shared_data"), "display_item", fromVersion, toVersion);
            return null;
        });
        MCTypeRegistry.SAVED_DATA_MAP_DATA.addStructureConverter(new DataConverter<MapType, MapType>(3807, 1){
            private static transient /* synthetic */ String uJGRYSqcnl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType root, long sourceVersion, long toVersion) {
                MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                ListType banners = data.getList("banners", ObjectType.MAP);
                if (banners == null) {
                    return null;
                }
                int len = banners.size();
                for (int i = 0; i < len; ++i) {
                    V3807.flattenBlockPos(banners.getMap(i), "Pos");
                }
                return null;
            }
        });
    }

    private V3807() {
    }
}

