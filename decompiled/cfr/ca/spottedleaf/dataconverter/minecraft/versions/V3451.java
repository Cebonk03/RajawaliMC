/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V3451 {
    private static final int VERSION = 3451;
    private static transient /* synthetic */ String qpTCbRaBYV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void removeLight(MapType data) {
        data.remove("isLightOn");
        ListType sections = data.getList("sections", ObjectType.MAP);
        if (sections == null) {
            return;
        }
        int len = sections.size();
        for (int i = 0; i < len; ++i) {
            MapType section = sections.getMap(i);
            section.remove("BlockLight");
            section.remove("SkyLight");
        }
    }

    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(3451){
            private static transient /* synthetic */ String nGYyFqUFRe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                V3451.removeLight(data);
                return null;
            }
        });
    }

    private V3451() {
    }
}

