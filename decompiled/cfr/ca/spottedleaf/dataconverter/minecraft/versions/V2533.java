/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V2533 {
    private static final int VERSION = 2533;
    private static transient /* synthetic */ String vfdoEVTgHJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", new DataConverter<MapType, MapType>(2533){
            private static transient /* synthetic */ String tBlPxSCxCm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType attributes = data.getList("Attributes", ObjectType.MAP);
                if (attributes == null) {
                    return null;
                }
                int len = attributes.size();
                for (int i = 0; i < len; ++i) {
                    MapType attribute = attributes.getMap(i);
                    if (!"generic.follow_range".equals(attribute.getString("Name")) || attribute.getDouble("Base") != 16.0) continue;
                    attribute.setDouble("Base", 48.0);
                }
                return null;
            }
        });
    }

    private V2533() {
    }
}

