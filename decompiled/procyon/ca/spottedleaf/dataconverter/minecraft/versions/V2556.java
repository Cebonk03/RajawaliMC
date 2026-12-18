// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2556
{
    public static final int VERSION = 2556;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(2556) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String val = data.getString("fancyGraphics");
                if (val == null) {
                    return null;
                }
                data.remove("fancyGraphics");
                data.setString("graphicsMode", "true".equals(val) ? "1" : "0");
                return null;
            }
        });
    }
    
    private V2556() {
    }
}
