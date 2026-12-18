// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V3828
{
    private static final int VERSION = 3828;
    
    public static void register() {
        MCTypeRegistry.VILLAGER_TRADE.addStructureConverter(new DataConverter<MapType, MapType>(3828) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final MapType buyB = data.getMap("buyB");
                if (buyB == null) {
                    return null;
                }
                final String id = NamespaceUtil.correctNamespace(buyB.getString("id", "minecraft:air"));
                final int count = buyB.getInt("count", 0);
                if ("minecraft:air".equals(id) || count <= 0) {
                    data.remove("buyB");
                }
                return null;
            }
        });
    }
    
    private V3828() {
    }
}
