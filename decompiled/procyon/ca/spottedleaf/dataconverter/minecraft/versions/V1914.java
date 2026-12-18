// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V1914
{
    private static final int VERSION = 1914;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:chest", new DataConverter<MapType, MapType>(1914) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String lootTable = data.getString("LootTable");
                if ("minecraft:chests/village_blacksmith".equals(lootTable)) {
                    data.setString("LootTable", "minecraft:chests/village/village_weaponsmith");
                }
                return null;
            }
        });
    }
    
    private V1914() {
    }
}
