// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;

public final class V2516
{
    private static final int VERSION = 2516;
    
    public static void register() {
        final DataConverter<MapType, MapType> gossipUUIDConverter = new DataConverter<MapType, MapType>(2516) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final ListType gossips = data.getList("Gossips", ObjectType.MAP);
                if (gossips == null) {
                    return null;
                }
                for (int i = 0, len = gossips.size(); i < len; ++i) {
                    V2514.replaceUUIDLeastMost(gossips.getMap(i), "Target", "Target");
                }
                return null;
            }
        };
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:villager", gossipUUIDConverter);
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:zombie_villager", gossipUUIDConverter);
    }
    
    private V2516() {
    }
}
