/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4535 {
    private static final int VERSION = 4535;
    private static transient /* synthetic */ String mLIMalVwjq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:copper_golem", new DataConverter<MapType, MapType>(4535){
            private static transient /* synthetic */ String TNCRaZbsDS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                switch (data.getInt("weather_state", 0)) {
                    case 1: {
                        data.setString("weather_state", "exposed");
                        break;
                    }
                    case 2: {
                        data.setString("weather_state", "weathered");
                        break;
                    }
                    case 3: {
                        data.setString("weather_state", "oxidized");
                        break;
                    }
                    default: {
                        data.setString("weather_state", "unaffected");
                    }
                }
                return null;
            }
        });
    }

    private V4535() {
    }
}

