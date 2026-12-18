// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4081
{
    private static final int VERSION = 4081;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:salmon", new DataConverter<MapType, MapType>(4081) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if ("large".equals(data.getString("type"))) {
                    return null;
                }
                data.setString("type", "medium");
                return null;
            }
        });
    }
    
    private V4081() {
    }
}
