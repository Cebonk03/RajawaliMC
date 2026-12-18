/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4439 {
    private static final int VERSION = 4439;
    private static transient /* synthetic */ String kBrxfbpiYp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(4439){
            private static transient /* synthetic */ String ANShIlnjOY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (data.getDouble("fall_distance", -1.0) == 0.0) {
                    data.remove("fall_distance");
                }
                return null;
            }
        });
    }

    private V4439() {
    }
}

