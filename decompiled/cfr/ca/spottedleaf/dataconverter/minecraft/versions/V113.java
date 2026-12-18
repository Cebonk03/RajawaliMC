/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V113 {
    private static final int VERSION = 113;
    private static transient /* synthetic */ String KlfdPZDTXf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static void checkList(MapType data, String id, int requiredLength) {
        ListType list = data.getList(id, ObjectType.FLOAT);
        if (list != null && list.size() == requiredLength) {
            for (int i = 0; i < requiredLength; ++i) {
                if (list.getFloat(i) == 0.0f) continue;
                return;
            }
        }
        data.remove(id);
    }

    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(113){
            private static transient /* synthetic */ String VYsNLCSvvK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V113.checkList(data, "HandDropChances", 2);
                V113.checkList(data, "ArmorDropChances", 4);
                return null;
            }
        });
    }

    private V113() {
    }
}

