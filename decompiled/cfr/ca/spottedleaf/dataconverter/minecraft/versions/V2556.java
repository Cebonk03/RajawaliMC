/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V2556 {
    public static final int VERSION = 2556;
    private static transient /* synthetic */ String mxxhXbQjDz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(2556){
            private static transient /* synthetic */ String KjGJIBchzu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public MapType convert(MapType data, long sourceVersion, long toVersion) {
                String val = data.getString("fancyGraphics");
                if (val == null) {
                    return null;
                }
                data.remove("fancyGraphics");
                data.setString("graphicsMode", "true".equals(val) ? "1" : "0");
                return null;
            }
        });
    }

    private V2556() {
    }
}

