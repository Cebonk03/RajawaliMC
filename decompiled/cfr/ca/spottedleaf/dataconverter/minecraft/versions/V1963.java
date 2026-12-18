/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V1963 {
    private static final int VERSION = 1963;
    private static transient /* synthetic */ String wPzSrZrfHh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", new DataConverter<MapType, MapType>(1963){
            private static transient /* synthetic */ String nfVQdJXPWI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                ListType gossips = data.getList("Gossips", ObjectType.MAP);
                if (gossips == null) {
                    return null;
                }
                int i = 0;
                while (i < gossips.size()) {
                    MapType gossip = gossips.getMap(i);
                    if ("golem".equals(gossip.getString("Type"))) {
                        gossips.remove(i);
                        continue;
                    }
                    ++i;
                }
                return null;
            }
        });
    }

    private V1963() {
    }
}

