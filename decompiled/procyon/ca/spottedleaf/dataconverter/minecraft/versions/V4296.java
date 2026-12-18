// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V4296
{
    private static final int VERSION = 4296;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:area_effect_cloud", new DataConverter<MapType, MapType>(4296) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.setFloat("potion_duration_scale", 0.25f);
                return null;
            }
        });
    }
    
    private V4296() {
    }
}
