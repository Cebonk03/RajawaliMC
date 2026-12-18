/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3565 {
    private static final int VERSION = 3565;
    private static transient /* synthetic */ String ONJtpGqvOK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.SAVED_DATA_RANDOM_SEQUENCES.addStructureConverter(new DataConverter<MapType, MapType>(3565){
            private static transient /* synthetic */ String SPVxNZAPtD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType root, long sourceVersion, long toVersion) {
                MapType oldData = root.getMap("data");
                if (oldData == null) {
                    return null;
                }
                MapType newData = root.getTypeUtil().createEmptyMap();
                root.setMap("data", newData);
                newData.setMap("sequences", oldData);
                return null;
            }
        });
    }

    private V3565() {
    }
}

