// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3943
{
    private static final int VERSION = 3943;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3943) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String oldRange = data.getString("menuBackgroundBlurriness", "0.5");
                int newRange;
                try {
                    newRange = (int)Math.round(Double.parseDouble(oldRange) * 10.0);
                }
                catch (final NumberFormatException ex) {
                    newRange = 5;
                }
                data.setString("menuBackgroundBlurriness", Integer.toString(newRange));
                return null;
            }
        });
    }
    
    private V3943() {
    }
}
