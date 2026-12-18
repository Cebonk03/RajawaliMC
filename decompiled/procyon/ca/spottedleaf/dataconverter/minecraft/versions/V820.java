// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Map;
import java.util.HashMap;
import com.google.common.collect.ImmutableMap;

public final class V820
{
    private static final int VERSION = 820;
    
    public static void register() {
        ConverterAbstractItemRename.register(820, new HashMap<Object, String>((Map<? extends K, ? extends String>)ImmutableMap.of("minecraft:totem", "minecraft:totem_of_undying"))::get);
    }
    
    private V820() {
    }
}
