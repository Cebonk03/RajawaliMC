/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.converters.helpers;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCValueType;
import java.util.function.Function;

public final class ConverterAbstractStringValueTypeRename {
    private static transient /* synthetic */ String aRvqAqXbpx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ConverterAbstractStringValueTypeRename() {
    }

    public static void register(int version, MCValueType type, Function<String, String> renamer) {
        ConverterAbstractStringValueTypeRename.register(version, 0, type, renamer);
    }

    public static void register(int version, int subVersion, MCValueType type, final Function<String, String> renamer) {
        type.addConverter(new DataConverter<Object, Object>(version, subVersion){
            private static transient /* synthetic */ String mhUlqqTiTT = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public Object convert(Object data, long sourceVersion, long toVersion) {
                String ret = data instanceof String ? (String)renamer.apply((String)data) : null;
                return ret == data ? null : ret;
            }
        });
    }
}

