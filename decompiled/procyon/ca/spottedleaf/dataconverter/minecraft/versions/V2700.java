// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V2700
{
    private static final int VERSION = 2700;
    
    public static void register() {
        ConverterAbstractBlockRename.register(2700, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:cave_vines_head", "minecraft:cave_vines", "minecraft:cave_vines_body", "minecraft:cave_vines_plant"))::get);
    }
    
    private V2700() {
    }
}
