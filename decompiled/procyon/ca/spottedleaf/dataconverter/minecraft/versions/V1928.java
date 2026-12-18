// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V1928
{
    private static final int VERSION = 1928;
    
    public static void register() {
        ConverterAbstractEntityRename.register(1928, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:illager_beast", "minecraft:ravager"))::get);
        ConverterAbstractItemRename.register(1928, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:illager_beast_spawn_egg", "minecraft:ravager_spawn_egg"))::get);
    }
    
    private V1928() {
    }
}
