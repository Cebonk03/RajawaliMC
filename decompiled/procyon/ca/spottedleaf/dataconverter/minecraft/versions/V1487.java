// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V1487
{
    private static final int VERSION = 1487;
    
    public static void register() {
        final Map<String, String> remap = new HashMap<String, String>(ImmutableMap.of("minecraft:prismarine_bricks_slab", "minecraft:prismarine_brick_slab", "minecraft:prismarine_bricks_stairs", "minecraft:prismarine_brick_stairs"));
        final int version = 1487;
        final Map<String, String> obj = remap;
        Objects.requireNonNull((HashMap)obj);
        ConverterAbstractItemRename.register(version, (Function<String, String>)obj::get);
        final int version2 = 1487;
        final Map<String, String> obj2 = remap;
        Objects.requireNonNull((HashMap)obj2);
        ConverterAbstractBlockRename.register(version2, (Function<String, String>)obj2::get);
    }
    
    private V1487() {
    }
}
