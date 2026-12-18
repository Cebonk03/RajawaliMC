/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4649 {
    public static final int VERSION = 4649;
    private static transient /* synthetic */ String jkSTdmlfgY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.DATA_COMPONENTS.addStructureConverter(new DataConverter<MapType, MapType>(4649){
            private static transient /* synthetic */ String xjeazLGXev = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType consumable = data.getMap("minecraft:consumable");
                if (consumable == null) {
                    return null;
                }
                String animation = consumable.getString("animation");
                if ("spear".equals(animation)) {
                    consumable.setString("animation", "trident");
                    return null;
                }
                return null;
            }
        });
    }

    private V4649() {
    }
}

