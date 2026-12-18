/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4657 {
    private static final int VERSION = 4657;
    private static transient /* synthetic */ String dCUVPFSIKd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.SAVED_DATA_WORLD_BORDER.addStructureConverter(new DataConverter<MapType, MapType>(4657){
            private static transient /* synthetic */ String NNFZnAsMKr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType root, long sourceVersion, long toVersion) {
                MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                data.setInt("warning_time", data.getInt("warning_time", 15) * 20);
                return null;
            }
        });
    }

    private V4657() {
    }
}

