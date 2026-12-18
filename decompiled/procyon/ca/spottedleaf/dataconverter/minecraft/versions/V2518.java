// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;

public final class V2518
{
    private static final int VERSION = 2518;
    private static final Map<String, String> FACING_RENAMES;
    
    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addConverterForId("minecraft:jigsaw", new DataConverter<MapType, MapType>(2518) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                final String type = data.getString("attachement_type", "minecraft:empty");
                final String pool = data.getString("target_pool", "minecraft:empty");
                data.remove("attachement_type");
                data.remove("target_pool");
                data.setString("name", type);
                data.setString("target", type);
                data.setString("pool", pool);
                return null;
            }
        });
        MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(2518) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!"minecraft:jigsaw".equals(data.getString("Name"))) {
                    return null;
                }
                final MapType properties = data.getMap("Properties");
                if (properties == null) {
                    return null;
                }
                final String facing = properties.getString("facing", "north");
                properties.remove("facing");
                properties.setString("orientation", V2518.FACING_RENAMES.getOrDefault(facing, facing));
                return null;
            }
        });
    }
    
    private V2518() {
    }
    
    static {
        FACING_RENAMES = new HashMap<String, String>(ImmutableMap.builder().put("down", "down_south").put("up", "up_north").put("north", "north_up").put("south", "south_up").put("west", "west_up").put("east", "east_up").build());
    }
}
