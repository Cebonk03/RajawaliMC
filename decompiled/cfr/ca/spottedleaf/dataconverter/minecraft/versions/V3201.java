/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3201 {
    private static final int VERSION = 3201;
    private static transient /* synthetic */ String UXFKdFIYZU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3201){
            private static transient /* synthetic */ String uxVIYPxlvl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private static void fixList(MapType data, String target) {
                if (data == null) {
                    return;
                }
                String curr = data.getString(target);
                if (curr == null) {
                    return;
                }
                data.setString(target, curr.replace("\"programer_art\"", "\"programmer_art\""));
            }

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                1.fixList(data, "resourcePacks");
                1.fixList(data, "incompatibleResourcePacks");
                return null;
            }
        });
    }

    private V3201() {
    }
}

