// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4294
{
    private static final int VERSION = 4294;
    
    public static void register() {
        MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(4294) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!"minecraft:creaking_heart".equals(data.getString("Name"))) {
                    return null;
                }
                final MapType properties = data.getMap("Properties");
                if (properties == null) {
                    return null;
                }
                final String active = properties.getString("active");
                if (active == null) {
                    return null;
                }
                properties.remove("active");
                properties.setString("creaking_heart_state", active.equals("true") ? "awake" : "uprooted");
                return null;
            }
        });
    }
    
    private V4294() {
    }
}
