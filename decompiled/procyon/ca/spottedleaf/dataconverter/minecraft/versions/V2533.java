// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2533
{
    private static final int VERSION = 2533;
    
    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", new DataConverter<MapType, MapType>(2533) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final ListType attributes = data.getList("Attributes", ObjectType.MAP);
                if (attributes == null) {
                    return null;
                }
                for (int i = 0, len = attributes.size(); i < len; ++i) {
                    final MapType attribute = attributes.getMap(i);
                    if ("generic.follow_range".equals(attribute.getString("Name"))) {
                        if (attribute.getDouble("Base") == 16.0) {
                            attribute.setDouble("Base", 48.0);
                        }
                    }
                }
                return null;
            }
        });
    }
    
    private V2533() {
    }
}
