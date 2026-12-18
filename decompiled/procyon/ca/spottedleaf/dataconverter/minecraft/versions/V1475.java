// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V1475
{
    private static final int VERSION = 1475;
    
    public static void register() {
        ConverterAbstractBlockRename.register(1475, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:flowing_water", "minecraft:water", "minecraft:flowing_lava", "minecraft:lava"))::get);
    }
    
    private V1475() {
    }
}
