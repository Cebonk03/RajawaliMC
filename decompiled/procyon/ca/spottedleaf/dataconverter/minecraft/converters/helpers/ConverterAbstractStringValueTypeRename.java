// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.converters.helpers;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCValueType;

public final class ConverterAbstractStringValueTypeRename
{
    private ConverterAbstractStringValueTypeRename() {
    }
    
    public static void register(final int version, final MCValueType type, final Function<String, String> renamer) {
        register(version, 0, type, renamer);
    }
    
    public static void register(final int version, final int subVersion, final MCValueType type, final Function<String, String> renamer) {
        type.addConverter(new DataConverter<Object, Object>(version, subVersion) {
            @Override
            public Object convert(final Object data, final long sourceVersion, final long toVersion) {
                final String ret = (data instanceof String) ? renamer.apply(data) : null;
                return (ret == data) ? null : ret;
            }
        });
    }
}
