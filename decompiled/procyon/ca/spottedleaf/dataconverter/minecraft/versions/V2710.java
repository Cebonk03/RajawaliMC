// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.stats.ConverterAbstractStatsRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V2710
{
    private static final int VERSION = 2710;
    
    public static void register() {
        ConverterAbstractStatsRename.register(2710, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:play_one_minute", "minecraft:play_time"))::get);
    }
    
    private V2710() {
    }
}
