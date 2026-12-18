/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;

public final class V3833 {
    private static final int VERSION = 3833;
    private static transient /* synthetic */ String gEQorPXrRU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:brushable_block", new DataConverter<MapType, MapType>(3833){
            private static transient /* synthetic */ String XevOyTMQKt = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType item = data.getMap("item");
                if (item == null) {
                    return null;
                }
                String id = NamespaceUtil.correctNamespace(item.getString("id", "minecraft:air"));
                int count = item.getInt("count", 0);
                if ("minecraft:air".equals(id) || count <= 0) {
                    data.remove("item");
                }
                return null;
            }
        });
    }

    private V3833() {
    }
}

