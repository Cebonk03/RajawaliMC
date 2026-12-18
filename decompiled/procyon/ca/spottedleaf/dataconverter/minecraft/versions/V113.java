// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V113
{
    private static final int VERSION = 113;
    
    private static void checkList(final MapType data, final String id, final int requiredLength) {
        final ListType list = data.getList(id, ObjectType.FLOAT);
        if (list != null && list.size() == requiredLength) {
            for (int i = 0; i < requiredLength; ++i) {
                if (list.getFloat(i) != 0.0f) {
                    return;
                }
            }
        }
        data.remove(id);
    }
    
    public static void register() {
        MCTypeRegistry.ENTITY.addStructureConverter(new DataConverter<MapType, MapType>(113) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                V113.checkList(data, "HandDropChances", 2);
                V113.checkList(data, "ArmorDropChances", 4);
                return null;
            }
        });
    }
    
    private V113() {
    }
}
