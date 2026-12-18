// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.attributes.ConverterAbstractOldAttributesRename;
import java.util.Objects;
import java.util.HashMap;
import java.util.Map;

public final class V3814
{
    private static final int VERSION = 3814;
    
    public static void register() {
        final Map<String, String> renames = new HashMap<String, String>((Map<? extends String, ? extends String>)Map.of("minecraft:horse.jump_strength", "minecraft:generic.jump_strength"));
        final int version = 3814;
        final Map<String, String> obj = renames;
        Objects.requireNonNull((HashMap)obj);
        ConverterAbstractOldAttributesRename.register(version, (Function<String, String>)obj::get);
    }
    
    private V3814() {
    }
}
