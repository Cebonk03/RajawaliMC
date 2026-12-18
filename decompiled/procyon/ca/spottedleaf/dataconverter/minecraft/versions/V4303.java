// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class V4303
{
    private static final int VERSION = 4303;
    
    public static void register() {
        final DataConverter<MapType, MapType> fallConverter = new DataConverter<MapType, MapType>(4303) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!data.hasKey("FallDistance")) {
                    return null;
                }
                final float fallDistance = data.getFloat("FallDistance", 0.0f);
                data.remove("FallDistance");
                data.setDouble("fall_distance", fallDistance);
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addStructureConverter(fallConverter);
        MCTypeRegistry.PLAYER.addStructureConverter(fallConverter);
    }
    
    private V4303() {
    }
}
