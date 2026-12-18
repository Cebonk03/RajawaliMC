// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3201
{
    private static final int VERSION = 3201;
    
    public static void register() {
        MCTypeRegistry.OPTIONS.addStructureConverter(new DataConverter<MapType, MapType>(3201) {
            private static void fixList(final MapType data, final String target) {
                if (data == null) {
                    return;
                }
                final String curr = data.getString(target);
                if (curr == null) {
                    return;
                }
                data.setString(target, curr.replace("\"programer_art\"", "\"programmer_art\""));
            }
            
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                fixList(data, "resourcePacks");
                fixList(data, "incompatibleResourcePacks");
                return null;
            }
        });
    }
    
    private V3201() {
    }
}
