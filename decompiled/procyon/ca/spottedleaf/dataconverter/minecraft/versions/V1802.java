// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V1802
{
    private static final int VERSION = 1802;
    
    public static void register() {
        ConverterAbstractBlockRename.register(1802, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:stone_slab", "minecraft:smooth_stone_slab", "minecraft:sign", "minecraft:oak_sign", "minecraft:wall_sign", "minecraft:oak_wall_sign"))::get);
        ConverterAbstractItemRename.register(1802, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:stone_slab", "minecraft:smooth_stone_slab", "minecraft:sign", "minecraft:oak_sign"))::get);
    }
    
    private V1802() {
    }
}
