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

public final class V2717
{
    private static final int VERSION = 2717;
    
    public static void register() {
        final Map<String, String> rename = new HashMap<String, String>(ImmutableMap.of("minecraft:azalea_leaves_flowers", "minecraft:flowering_azalea_leaves"));
        final int version = 2717;
        final Map<String, String> obj = rename;
        Objects.requireNonNull((HashMap)obj);
        ConverterAbstractItemRename.register(version, (Function<String, String>)obj::get);
        final int version2 = 2717;
        final Map<String, String> obj2 = rename;
        Objects.requireNonNull((HashMap)obj2);
        ConverterAbstractBlockRename.register(version2, (Function<String, String>)obj2::get);
    }
    
    private V2717() {
    }
}
