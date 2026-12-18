/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;

public final class V3108 {
    private static final int VERSION = 3108;
    private static transient /* synthetic */ String NgzjqKnNzC = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(3108){
            private static transient /* synthetic */ String uGFgvENIwc = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType context = data.getMap("__context");
                if ("minecraft:overworld".equals(context == null ? null : context.getString("dimension"))) {
                    return null;
                }
                data.remove("blending_data");
                return null;
            }
        });
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new DataConverter<MapType, MapType>(3108){
            private static transient /* synthetic */ String npWJabHLrz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                MapType tag = data.getMap("tag");
                if (tag == null) {
                    return null;
                }
                ListType enchants = tag.getList("Enchantments", ObjectType.MAP);
                if (enchants != null) {
                    int len = enchants.size();
                    for (int itr = 0; itr < len; ++itr) {
                        MapType enchant = enchants.getMap(itr);
                        if (!enchant.getString("id").equals("null")) continue;
                        enchant.setString("id", "glow:glow");
                    }
                }
                return null;
            }
        });
    }

    private V3108() {
    }
}

