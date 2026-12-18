// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V1483
{
    private static final int VERSION = 1483;
    
    public static void register() {
        ConverterAbstractEntityRename.register(1483, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:puffer_fish", "minecraft:pufferfish"))::get);
        ConverterAbstractItemRename.register(1483, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:puffer_fish_spawn_egg", "minecraft:pufferfish_spawn_egg"))::get);
        MCTypeRegistry.ENTITY.copyWalkers(1483, "minecraft:puffer_fish", "minecraft:pufferfish");
    }
    
    private V1483() {
    }
}
