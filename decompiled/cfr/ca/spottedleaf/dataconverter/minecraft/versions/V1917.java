/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1917 {
    private static final int VERSION = 1917;
    private static transient /* synthetic */ String XyGHZjpGHH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:cat", new DataConverter<MapType, MapType>(1917){
            private static transient /* synthetic */ String TfzpyRhhrf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (data.getInt("CatType") == 9) {
                    data.setInt("CatType", 10);
                }
                return null;
            }
        });
    }

    private V1917() {
    }
}

