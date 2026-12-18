/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataWalker;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4306 {
    private static final int VERSION = 4306;
    private static transient /* synthetic */ String LBKNoqAkRd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:potion", new DataConverter<MapType, MapType>(4306){
            private static transient /* synthetic */ String DyQHjlfMAj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private static boolean matchItem(MapType item, String id) {
                if (item == null) {
                    return false;
                }
                return id.equals(item.getString("id"));
            }

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                data.setString("id", 1.matchItem(data.getMap("Item"), "minecraft:lingering_potion") ? "minecraft:lingering_potion" : "minecraft:splash_potion");
                return null;
            }
        });
        MCTypeRegistry.ENTITY.copyWalkers(4306, "minecraft:potion", "minecraft:splash_potion");
        MCTypeRegistry.ENTITY.copyWalkers(4306, "minecraft:potion", "minecraft:lingering_potion");
        MCTypeRegistry.ENTITY.addWalker(4306, "minecraft:potion", DataWalker.noOp());
    }

    private V4306() {
    }
}

