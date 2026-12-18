// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V2680
{
    private static final int VERSION = 2680;
    
    public static void register() {
        ConverterAbstractItemRename.register(2680, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:grass_path", "minecraft:dirt_path"))::get);
        ConverterAbstractBlockRename.register(2680, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:grass_path", "minecraft:dirt_path"))::get);
    }
    
    private V2680() {
    }
}
