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

public final class V4541
{
    private static final int VERSION = 4541;
    private static final Map<String, String> CHAIN_RENAME;
    
    public static void register() {
        final int version = 4541;
        final Map<String, String> chain_RENAME = V4541.CHAIN_RENAME;
        Objects.requireNonNull(chain_RENAME);
        ConverterAbstractBlockRename.register(version, (Function<String, String>)chain_RENAME::get);
        final int version2 = 4541;
        final Map<String, String> chain_RENAME2 = V4541.CHAIN_RENAME;
        Objects.requireNonNull(chain_RENAME2);
        ConverterAbstractItemRename.register(version2, (Function<String, String>)chain_RENAME2::get);
    }
    
    private V4541() {
    }
    
    static {
        CHAIN_RENAME = new HashMap<String, String>((Map<? extends String, ? extends String>)Map.of("minecraft:chain", "minecraft:iron_chain"));
    }
}
