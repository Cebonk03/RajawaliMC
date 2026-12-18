/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4305 {
    private static final int VERSION = 4305;
    private static transient /* synthetic */ String yKpkdbMNEA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(4305){
            private static transient /* synthetic */ String vkbXeYXjXm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (!"minecraft:test_block".equals(data.getString("Name"))) {
                    return null;
                }
                MapType properties = data.getMap("Properties");
                if (properties == null) {
                    return null;
                }
                String mode = properties.getString("test_block_mode");
                if (mode == null) {
                    return null;
                }
                properties.remove("test_block_mode");
                properties.setString("mode", mode);
                return null;
            }
        });
    }

    private V4305() {
    }
}

