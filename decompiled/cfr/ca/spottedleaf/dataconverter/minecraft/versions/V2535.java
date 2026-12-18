/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V2535 {
    private static final int VERSION = 2535;
    private static transient /* synthetic */ String qGfrtJXYmE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:shulker", new DataConverter<MapType, MapType>(2535){
            private static transient /* synthetic */ String fojGTGiXrx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType rotation = data.getList("Rotation", ObjectType.FLOAT);
                if (rotation == null || rotation.size() == 0) {
                    return null;
                }
                rotation.setFloat(0, rotation.getFloat(0) - 180.0f);
                return null;
            }
        });
    }

    private V2535() {
    }
}

