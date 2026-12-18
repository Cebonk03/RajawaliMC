/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V4291 {
    public static final int VERSION = 4291;
    private static transient /* synthetic */ String ermuWAFAfD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TEXT_COMPONENT.addStructureConverter(new DataConverter<Object, Object>(4291){
            private static final String[] BOOLEAN_PATHS_TO_CONVERT = new String[]{"bold", "italic", "underlined", "strikethrough", "obfuscated", "interpret"};
            private static transient /* synthetic */ String YmWXxQkxDY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            private static void convertToBoolean(MapType data, String path) {
                String value = data.getString(path);
                if (value != null) {
                    data.setBoolean(path, Boolean.parseBoolean(value));
                }
            }

            @Override
            public Object convert(Object data, long sourceVersion, long toVersion) {
                if (data instanceof MapType) {
                    MapType root = (MapType)data;
                    for (String path : BOOLEAN_PATHS_TO_CONVERT) {
                        1.convertToBoolean(root, path);
                    }
                }
                return null;
            }
        });
    }

    private V4291() {
    }
}

