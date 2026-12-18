/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4294 {
    private static final int VERSION = 4294;
    private static transient /* synthetic */ String NtLiqafDyV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(4294){
            private static transient /* synthetic */ String rsvpAJhSGK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                if (!"minecraft:creaking_heart".equals(data.getString("Name"))) {
                    return null;
                }
                MapType properties = data.getMap("Properties");
                if (properties == null) {
                    return null;
                }
                String active = properties.getString("active");
                if (active == null) {
                    return null;
                }
                properties.remove("active");
                properties.setString("creaking_heart_state", active.equals("true") ? "awake" : "uprooted");
                return null;
            }
        });
    }

    private V4294() {
    }
}

