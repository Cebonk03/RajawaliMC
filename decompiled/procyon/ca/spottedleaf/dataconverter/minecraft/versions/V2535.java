// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2535
{
    private static final int VERSION = 2535;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:shulker", new DataConverter<MapType, MapType>(2535) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final ListType rotation = data.getList("Rotation", ObjectType.FLOAT);
                if (rotation == null || rotation.size() == 0) {
                    return null;
                }
                rotation.setFloat(0, rotation.getFloat(0) - 180.0f);
                return null;
            }
        });
    }
    
    private V2535() {
    }
}
