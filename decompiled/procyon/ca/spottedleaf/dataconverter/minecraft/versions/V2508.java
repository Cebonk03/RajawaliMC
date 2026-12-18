// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V2508
{
    private static final int VERSION = 2508;
    
    public static void register() {
        final Map<String, String> remap = new HashMap<String, String>(ImmutableMap.of("minecraft:warped_fungi", "minecraft:warped_fungus", "minecraft:crimson_fungi", "minecraft:crimson_fungus"));
        final int version = 2508;
        final Map<String, String> obj = remap;
        Objects.requireNonNull((HashMap)obj);
        ConverterAbstractBlockRename.register(version, (Function<String, String>)obj::get);
        final int version2 = 2508;
        final Map<String, String> obj2 = remap;
        Objects.requireNonNull((HashMap)obj2);
        ConverterAbstractItemRename.register(version2, (Function<String, String>)obj2::get);
    }
    
    private V2508() {
    }
}
