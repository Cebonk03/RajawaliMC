/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1914 {
    private static final int VERSION = 1914;
    private static transient /* synthetic */ String FjNzQzKCZQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:chest", new DataConverter<MapType, MapType>(1914){
            private static transient /* synthetic */ String gWlsyttvby = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                String lootTable = data.getString("LootTable");
                if ("minecraft:chests/village_blacksmith".equals(lootTable)) {
                    data.setString("LootTable", "minecraft:chests/village/village_weaponsmith");
                }
                return null;
            }
        });
    }

    private V1914() {
    }
}

