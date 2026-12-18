// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1500
{
    private static final int VERSION = 1500;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addConverterForId("DUMMY", new DataConverter<MapType, MapType>(1500) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.setBoolean("keepPacked", true);
                return null;
            }
        });
    }
    
    private V1500() {
    }
}
