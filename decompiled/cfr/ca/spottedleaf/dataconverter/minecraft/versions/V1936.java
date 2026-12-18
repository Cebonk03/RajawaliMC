/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1936 {
    private static final int VERSION = 1936;
    private static transient /* synthetic */ String zFpdpTPDBg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(1936){
            private static transient /* synthetic */ String vTDYmvugpF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                String chatOpacity = data.getString("chatOpacity");
                if (chatOpacity != null) {
                    data.setString("textBackgroundOpacity", Double.toString(V1936.calculateBackground(chatOpacity)));
                }
                return null;
            }
        });
    }

    private static double calculateBackground(String opacity) {
        try {
            double d = 0.9 * Double.parseDouble(opacity) + 0.1;
            return d / 2.0;
        }
        catch (NumberFormatException ex) {
            return 0.5;
        }
    }

    private V1936() {
    }
}

