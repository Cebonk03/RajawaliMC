// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4537
{
    private static final int VERSION = 4537;
    
    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new DataConverter<MapType, MapType>(4537) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V3451.removeLight(data);
                return null;
            }
        });
    }
    
    private V4537() {
    }
}
