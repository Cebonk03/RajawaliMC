// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Iterator;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2218
{
    private static final int VERSION = 2218;
    
    public static void register() {
        MCTypeRegistry.POI_CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(2218) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType sections = data.getMap("Sections");
                if (sections == null) {
                    return null;
                }
                for (final String key : sections.keys()) {
                    final MapType section = sections.getMap(key);
                    section.remove("Valid");
                }
                return null;
            }
        });
    }
    
    private V2218() {
    }
}
