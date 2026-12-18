// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;

public final class V3800
{
    private static final int VERSION = 3800;
    
    public static void register() {
        final Map<String, String> renames = new HashMap<String, String>((Map<? extends String, ? extends String>)Map.of("minecraft:scute", "minecraft:turtle_scute"));
        final int version = 3800;
        final Map<String, String> obj = renames;
        Objects.requireNonNull((HashMap)obj);
        ConverterAbstractItemRename.register(version, (Function<String, String>)obj::get);
    }
    
    private V3800() {
    }
}
