/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4057 {
    private static final int VERSION = 4057;
    private static transient /* synthetic */ String ipWTMKHFuP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(4057){
            private static transient /* synthetic */ String YjAkWoXRCe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType carvingMasks = data.getMap("CarvingMasks");
                if (carvingMasks == null) {
                    return null;
                }
                data.remove("CarvingMasks");
                long[] airMask = carvingMasks.getLongs("AIR");
                if (airMask != null) {
                    data.setLongs("carving_mask", airMask);
                }
                return null;
            }
        });
    }

    private V4057() {
    }
}

