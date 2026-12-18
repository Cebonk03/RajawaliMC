// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3093
{
    private static final int VERSION = 3093;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:goat", new DataConverter<MapType, MapType>(3093) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                data.setBoolean("HasLeftHorn", true);
                data.setBoolean("HasRightHorn", true);
                return null;
            }
        });
    }
    
    private V3093() {
    }
}
