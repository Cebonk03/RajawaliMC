// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class V2702
{
    private static final int VERSION = 2702;
    
    public static void register() {
        final DataConverter<MapType, MapType> arrowConverter = new DataConverter<MapType, MapType>(2702) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (data.hasKey("pickup")) {
                    return null;
                }
                final boolean player = data.getBoolean("player", true);
                data.remove("player");
                data.setByte("pickup", (byte)(player ? 1 : 0));
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:arrow", arrowConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:spectral_arrow", arrowConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:trident", arrowConverter);
    }
    
    private V2702() {
    }
}
