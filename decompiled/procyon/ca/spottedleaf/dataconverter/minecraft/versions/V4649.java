// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4649
{
    public static final int VERSION = 4649;
    
    public static void register() {
        MCTypeRegistry.DATA_COMPONENTS.addStructureConverter(new DataConverter<MapType, MapType>(4649) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType consumable = data.getMap("minecraft:consumable");
                if (consumable == null) {
                    return null;
                }
                final String animation = consumable.getString("animation");
                if ("spear".equals(animation)) {
                    consumable.setString("animation", "trident");
                    return null;
                }
                return null;
            }
        });
    }
    
    private V4649() {
    }
}
