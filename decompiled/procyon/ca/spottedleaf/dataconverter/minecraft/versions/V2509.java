// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V2509
{
    private static final int VERSION = 2509;
    
    public static void register() {
        ConverterAbstractItemRename.register(2509, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:zombie_pigman_spawn_egg", "minecraft:zombified_piglin_spawn_egg"))::get);
        ConverterAbstractEntityRename.register(2509, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:zombie_pigman", "minecraft:zombified_piglin"))::get);
    }
    
    private V2509() {
    }
}
