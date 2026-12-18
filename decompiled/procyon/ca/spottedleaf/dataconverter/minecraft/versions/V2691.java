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

public final class V2691
{
    private static final int VERSION = 2691;
    private static final Map<String, String> RENAMES;
    
    public static void register() {
        final int version = 2691;
        final Map<String, String> renames = V2691.RENAMES;
        Objects.requireNonNull(renames);
        ConverterAbstractItemRename.register(version, (Function<String, String>)renames::get);
        final int version2 = 2691;
        final Map<String, String> renames2 = V2691.RENAMES;
        Objects.requireNonNull(renames2);
        ConverterAbstractBlockRename.register(version2, (Function<String, String>)renames2::get);
    }
    
    private V2691() {
    }
    
    static {
        RENAMES = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:waxed_copper", "minecraft:waxed_copper_block").put("minecraft:oxidized_copper_block", "minecraft:oxidized_copper").put("minecraft:weathered_copper_block", "minecraft:weathered_copper").put("minecraft:exposed_copper_block", "minecraft:exposed_copper").build());
    }
}
