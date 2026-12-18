// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2852
{
    private static final int VERSION = 2852;
    
    public static void register() {
        MCTypeRegistry.WORLD_GEN_SETTINGS.addStructureConverter(new DataConverter<MapType, MapType>(2852) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType dimensions = data.getMap("dimensions");
                for (final String dimensionKey : dimensions.keys()) {
                    final MapType dimension = dimensions.getMap(dimensionKey);
                    if (!dimension.hasKey("type")) {
                        throw new IllegalStateException("Unable load old custom worlds.");
                    }
                }
                return null;
            }
        });
    }
    
    private V2852() {
    }
}
