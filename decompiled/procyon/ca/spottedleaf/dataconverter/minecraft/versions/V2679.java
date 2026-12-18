// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2679
{
    private static final int VERSION = 2679;
    
    public static void register() {
        MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(2679) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!"minecraft:cauldron".equals(data.getString("Name"))) {
                    return null;
                }
                final MapType properties = data.getMap("Properties");
                if (properties == null) {
                    return null;
                }
                if (properties.getString("level", "0").equals("0")) {
                    data.remove("Properties");
                    return null;
                }
                data.setString("Name", "minecraft:water_cauldron");
                return null;
            }
        });
    }
    
    private V2679() {
    }
}
