// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import java.util.Objects;
import java.util.Map;

public final class V3692
{
    private static final int VERSION = 3692;
    private static final Map<String, String> GRASS_RENAME;
    
    public static void register() {
        final int version = 3692;
        final Map<String, String> grass_RENAME = V3692.GRASS_RENAME;
        Objects.requireNonNull(grass_RENAME);
        ConverterAbstractBlockRename.register(version, (Function<String, String>)grass_RENAME::get);
        final int version2 = 3692;
        final Map<String, String> grass_RENAME2 = V3692.GRASS_RENAME;
        Objects.requireNonNull(grass_RENAME2);
        ConverterAbstractItemRename.register(version2, (Function<String, String>)grass_RENAME2::get);
    }
    
    private V3692() {
    }
    
    static {
        GRASS_RENAME = new HashMap<String, String>((Map<? extends String, ? extends String>)Map.of("minecraft:grass", "minecraft:short_grass"));
    }
}
