// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V505
{
    private static final int VERSION = 505;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(505) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.setString("useVbo", "true");
                return null;
            }
        });
    }
    
    private V505() {
    }
}
