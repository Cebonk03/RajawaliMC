/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1456 {
    private static final int VERSION = 1456;
    private static transient /* synthetic */ String oXiaACQDgi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static byte direction2dTo3d(byte old) {
        switch (old) {
            case 0: {
                return 3;
            }
            case 1: {
                return 4;
            }
            default: {
                return 2;
            }
            case 3: 
        }
        return 5;
    }

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:item_frame", new DataConverter<MapType, MapType>(1456){
            private static transient /* synthetic */ String grUDTvMgzM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                data.setByte("Facing", V1456.direction2dTo3d(data.getByte("Facing")));
                return null;
            }
        });
    }

    private V1456() {
    }
}

