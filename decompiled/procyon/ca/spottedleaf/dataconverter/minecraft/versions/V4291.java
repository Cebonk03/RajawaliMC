// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4291
{
    public static final int VERSION = 4291;
    
    public static void register() {
        MCTypeRegistry.TEXT_COMPONENT.addStructureConverter(new DataConverter<Object, Object>(4291) {
            private static final String[] BOOLEAN_PATHS_TO_CONVERT;
            
            private static void convertToBoolean(final MapType data, final String path) {
                final String value = data.getString(path);
                if (value != null) {
                    data.setBoolean(path, Boolean.parseBoolean(value));
                }
            }
            
            @Override
            public Object convert(final Object data, final long sourceVersion, final long toVersion) {
                if (data instanceof final MapType root) {
                    for (final String path : V4291$1.BOOLEAN_PATHS_TO_CONVERT) {
                        convertToBoolean(root, path);
                    }
                }
                return null;
            }
            
            static {
                BOOLEAN_PATHS_TO_CONVERT = new String[] { "bold", "italic", "underlined", "strikethrough", "obfuscated", "interpret" };
            }
        });
    }
    
    private V4291() {
    }
}
