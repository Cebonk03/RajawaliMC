// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3565
{
    private static final int VERSION = 3565;
    
    public static void register() {
        MCTypeRegistry.SAVED_DATA_RANDOM_SEQUENCES.addStructureConverter(new DataConverter<MapType, MapType>(3565) {
            @Override
            public MapType convert(final MapType root, final long sourceVersion, final long toVersion) {
                final MapType oldData = root.getMap("data");
                if (oldData == null) {
                    return null;
                }
                final MapType newData = root.getTypeUtil().createEmptyMap();
                root.setMap("data", newData);
                newData.setMap("sequences", oldData);
                return null;
            }
        });
    }
    
    private V3565() {
    }
}
