/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2852 {
    private static final int VERSION = 2852;
    private static transient /* synthetic */ String nCMNyiBljZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.WORLD_GEN_SETTINGS.addStructureConverter(new DataConverter<MapType, MapType>(2852){
            private static transient /* synthetic */ String UVwqqohHyY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType dimensions = data.getMap("dimensions");
                for (String dimensionKey : dimensions.keys()) {
                    MapType dimension = dimensions.getMap(dimensionKey);
                    if (dimension.hasKey("type")) continue;
                    throw new IllegalStateException("Unable load old custom worlds.");
                }
                return null;
            }
        });
    }

    private V2852() {
    }
}

