// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3833
{
    private static final int VERSION = 3833;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:brushable_block", new DataConverter<MapType, MapType>(3833) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType item = data.getMap("item");
                if (item == null) {
                    return null;
                }
                final String id = NamespaceUtil.correctNamespace(item.getString("id", "minecraft:air"));
                final int count = item.getInt("count", 0);
                if ("minecraft:air".equals(id) || count <= 0) {
                    data.remove("item");
                }
                return null;
            }
        });
    }
    
    private V3833() {
    }
}
