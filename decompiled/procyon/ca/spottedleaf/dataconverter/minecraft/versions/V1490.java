// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V1490
{
    private static final int VERSION = 1490;
    
    public static void register() {
        ConverterAbstractBlockRename.register(1490, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:melon_block", "minecraft:melon"))::get);
        ConverterAbstractItemRename.register(1490, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:melon_block", "minecraft:melon", "minecraft:melon", "minecraft:melon_slice", "minecraft:speckled_melon", "minecraft:glistering_melon_slice"))::get);
    }
    
    private V1490() {
    }
}
