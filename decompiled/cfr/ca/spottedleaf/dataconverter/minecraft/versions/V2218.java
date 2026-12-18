/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2218 {
    private static final int VERSION = 2218;
    private static transient /* synthetic */ String lDMZinbwGZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.POI_CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(2218){
            private static transient /* synthetic */ String eugcHbiDZf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType sections = data.getMap("Sections");
                if (sections == null) {
                    return null;
                }
                for (String key : sections.keys()) {
                    MapType section = sections.getMap(key);
                    section.remove("Valid");
                }
                return null;
            }
        });
    }

    private V2218() {
    }
}

