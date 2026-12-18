// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4657
{
    private static final int VERSION = 4657;
    
    public static void register() {
        MCTypeRegistry.SAVED_DATA_WORLD_BORDER.addStructureConverter(new DataConverter<MapType, MapType>(4657) {
            @Override
            public MapType convert(final MapType root, final long sourceVersion, final long toVersion) {
                final MapType data = root.getMap("data");
                if (data == null) {
                    return null;
                }
                data.setInt("warning_time", data.getInt("warning_time", 15) * 20);
                return null;
            }
        });
    }
    
    private V4657() {
    }
}
