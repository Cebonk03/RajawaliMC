/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3214 {
    private static final int VERSION = 3214;
    private static transient /* synthetic */ String ylLiXLdTOZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3214){
            private static transient /* synthetic */ String igFkfyMLah = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                String value = data.getString("ao");
                if ("0".equals(value)) {
                    data.setString("ao", "false");
                } else if ("1".equals(value) || "2".equals(value)) {
                    data.setString("ao", "true");
                }
                return null;
            }
        });
    }

    private V3214() {
    }
}

