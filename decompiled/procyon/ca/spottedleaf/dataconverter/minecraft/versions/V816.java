// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Locale;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V816
{
    private static final int VERSION = 816;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(816) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String lang = data.getString("lang");
                if (lang != null) {
                    data.setString("lang", lang.toLowerCase(Locale.ROOT));
                }
                return null;
            }
        });
    }
    
    private V816() {
    }
}
