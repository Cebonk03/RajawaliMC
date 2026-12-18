// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3214
{
    private static final int VERSION = 3214;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3214) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String value = data.getString("ao");
                if ("0".equals(value)) {
                    data.setString("ao", "false");
                }
                else if ("1".equals(value) || "2".equals(value)) {
                    data.setString("ao", "true");
                }
                return null;
            }
        });
    }
    
    private V3214() {
    }
}
