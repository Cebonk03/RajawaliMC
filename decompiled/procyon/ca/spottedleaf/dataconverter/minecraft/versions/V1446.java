// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1446
{
    private static final int VERSION = 1446;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(1446) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                for (String key : data.keys()) {
                    if (!key.startsWith("key_")) {
                        continue;
                    }
                    final String value = data.getString(key);
                    if (value.startsWith("key.mouse")) {
                        continue;
                    }
                    if (value.startsWith("scancode.")) {
                        continue;
                    }
                    data.setString(key, "key.keyboard." + value.substring("key.".length()));
                }
                return null;
            }
        });
    }
    
    private V1446() {
    }
}
