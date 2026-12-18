// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Objects;
import java.util.Map;

public final class V2696
{
    private static final int VERSION = 2696;
    private static final Map<String, String> RENAMES;
    
    public static void register() {
        final int version = 2696;
        final Map<String, String> renames = V2696.RENAMES;
        Objects.requireNonNull(renames);
        ConverterAbstractItemRename.register(version, (Function<String, String>)renames::get);
        final int version2 = 2696;
        final Map<String, String> renames2 = V2696.RENAMES;
        Objects.requireNonNull(renames2);
        ConverterAbstractBlockRename.register(version2, (Function<String, String>)renames2::get);
    }
    
    private V2696() {
    }
    
    static {
        RENAMES = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:grimstone", "minecraft:deepslate").put("minecraft:grimstone_slab", "minecraft:cobbled_deepslate_slab").put("minecraft:grimstone_stairs", "minecraft:cobbled_deepslate_stairs").put("minecraft:grimstone_wall", "minecraft:cobbled_deepslate_wall").put("minecraft:polished_grimstone", "minecraft:polished_deepslate").put("minecraft:polished_grimstone_slab", "minecraft:polished_deepslate_slab").put("minecraft:polished_grimstone_stairs", "minecraft:polished_deepslate_stairs").put("minecraft:polished_grimstone_wall", "minecraft:polished_deepslate_wall").put("minecraft:grimstone_tiles", "minecraft:deepslate_tiles").put("minecraft:grimstone_tile_slab", "minecraft:deepslate_tile_slab").put("minecraft:grimstone_tile_stairs", "minecraft:deepslate_tile_stairs").put("minecraft:grimstone_tile_wall", "minecraft:deepslate_tile_wall").put("minecraft:grimstone_bricks", "minecraft:deepslate_bricks").put("minecraft:grimstone_brick_slab", "minecraft:deepslate_brick_slab").put("minecraft:grimstone_brick_stairs", "minecraft:deepslate_brick_stairs").put("minecraft:grimstone_brick_wall", "minecraft:deepslate_brick_wall").put("minecraft:chiseled_grimstone", "minecraft:chiseled_deepslate").build());
    }
}
