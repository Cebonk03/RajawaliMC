// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.Collection;
import java.util.HashSet;
import com.google.common.collect.ImmutableSet;
import ca.spottedleaf.dataconverter.minecraft.converters.advancements.ConverterAbstractAdvancementsRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import java.util.Set;

public final class V2503
{
    private static final int VERSION = 2503;
    private static final Set<String> WALL_BLOCKS;
    
    private static void changeWallProperty(final MapType properties, final String path) {
        final String property = properties.getString(path);
        if (property != null) {
            properties.setString(path, "true".equals(property) ? "low" : "none");
        }
    }
    
    public static void register() {
        MCTypeRegistry.BLOCK_STATE.addStructureConverter(new DataConverter<MapType, MapType>(2503) {
            @Override
            public MapType convert(final MapType data, final long sourceVersion, final long toVersion) {
                if (!V2503.WALL_BLOCKS.contains(data.getString("Name"))) {
                    return null;
                }
                final MapType properties = data.getMap("Properties");
                if (properties == null) {
                    return null;
                }
                V2503.changeWallProperty(properties, "east");
                V2503.changeWallProperty(properties, "west");
                V2503.changeWallProperty(properties, "north");
                V2503.changeWallProperty(properties, "south");
                return null;
            }
        });
        ConverterAbstractAdvancementsRename.register(2503, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:recipes/misc/composter", "minecraft:recipes/decorations/composter"))::get);
    }
    
    private V2503() {
    }
    
    static {
        WALL_BLOCKS = new HashSet<String>(ImmutableSet.of("minecraft:andesite_wall", "minecraft:brick_wall", "minecraft:cobblestone_wall", "minecraft:diorite_wall", "minecraft:end_stone_brick_wall", "minecraft:granite_wall", "minecraft:mossy_cobblestone_wall", "minecraft:mossy_stone_brick_wall", "minecraft:nether_brick_wall", "minecraft:prismarine_wall", "minecraft:red_nether_brick_wall", "minecraft:red_sandstone_wall", "minecraft:sandstone_wall", "minecraft:stone_brick_wall"));
    }
}
