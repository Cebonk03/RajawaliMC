// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.ConverterAbstractStringValueTypeRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;

public final class V2552
{
    private static final int VERSION = 2552;
    
    public static void register() {
        ConverterAbstractStringValueTypeRename.register(2552, MCTypeRegistry.BIOME, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:nether", "minecraft:nether_wastes"))::get);
    }
    
    private V2552() {
    }
}
