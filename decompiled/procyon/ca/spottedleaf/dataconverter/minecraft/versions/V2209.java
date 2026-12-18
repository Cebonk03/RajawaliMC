// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.poi.ConverterAbstractPOIRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Objects;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V2209
{
    private static final int VERSION = 2209;
    
    public static void register() {
        final Map<String, String> renamedIds = new HashMap<String, String>(ImmutableMap.of("minecraft:bee_hive", "minecraft:beehive"));
        final int version = 2209;
        final Map<String, String> obj = renamedIds;
        Objects.requireNonNull((HashMap)obj);
        ConverterAbstractBlockRename.register(version, (Function<String, String>)obj::get);
        final int version2 = 2209;
        final Map<String, String> obj2 = renamedIds;
        Objects.requireNonNull((HashMap)obj2);
        ConverterAbstractItemRename.register(version2, (Function<String, String>)obj2::get);
        final int version3 = 2209;
        final Map<String, String> obj3 = renamedIds;
        Objects.requireNonNull((HashMap)obj3);
        ConverterAbstractPOIRename.register(version3, (Function<String, String>)obj3::get);
    }
    
    private V2209() {
    }
}
