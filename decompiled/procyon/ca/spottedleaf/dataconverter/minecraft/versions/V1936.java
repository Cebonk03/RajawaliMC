// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1936
{
    private static final int VERSION = 1936;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(1936) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String chatOpacity = data.getString("chatOpacity");
                if (chatOpacity != null) {
                    data.setString("textBackgroundOpacity", Double.toString(V1936.calculateBackground(chatOpacity)));
                }
                return null;
            }
        });
    }
    
    private static double calculateBackground(final String opacity) {
        try {
            final double d = 0.9 * Double.parseDouble(opacity) + 0.1;
            return d / 2.0;
        }
        catch (final NumberFormatException ex) {
            return 0.5;
        }
    }
    
    private V1936() {
    }
}
