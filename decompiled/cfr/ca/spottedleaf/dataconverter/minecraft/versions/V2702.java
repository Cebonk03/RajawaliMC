/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2702 {
    private static final int VERSION = 2702;
    private static transient /* synthetic */ String cSfnLAkAQm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        DataConverter<MapType, MapType> arrowConverter = new DataConverter<MapType, MapType>(2702){
            private static transient /* synthetic */ String hZlmuraavc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (data.hasKey("pickup")) {
                    return null;
                }
                boolean player = data.getBoolean("player", true);
                data.remove("player");
                data.setByte("pickup", player ? (byte)1 : 0);
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:arrow", arrowConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:spectral_arrow", arrowConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:trident", arrowConverter);
    }

    private V2702() {
    }
}

