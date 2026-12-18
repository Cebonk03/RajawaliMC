// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.Types;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1946
{
    private static final int VERSION = 1946;
    
    public static void register() {
        MCTypeRegistry.POI_CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(1946) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType sections = Types.NBT.createEmptyMap();
                data.setMap("Sections", sections);
                for (int y = 0; y < 16; ++y) {
                    final String key = Integer.toString(y);
                    final Object records = data.getGeneric(key);
                    if (records != null) {
                        data.remove(key);
                        final MapType section = Types.NBT.createEmptyMap();
                        section.setGeneric("Records", records);
                        sections.setMap(key, section);
                    }
                }
                return null;
            }
        });
    }
    
    private V1946() {
    }
}
