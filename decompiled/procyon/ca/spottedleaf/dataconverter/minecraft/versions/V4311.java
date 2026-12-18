// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.advancements.ConverterAbstractAdvancementsRename;
import java.util.Objects;
import java.util.Map;

public final class V4311
{
    private static final int VERSION = 4311;
    private static final Map<String, String> ADVANCEMENTS_RENAME;
    
    public static void register() {
        final int version = 4311;
        final Map<String, String> advancements_RENAME = V4311.ADVANCEMENTS_RENAME;
        Objects.requireNonNull(advancements_RENAME);
        ConverterAbstractAdvancementsRename.register(version, (Function<String, String>)advancements_RENAME::get);
    }
    
    private V4311() {
    }
    
    static {
        (ADVANCEMENTS_RENAME = new HashMap<String, String>()).put("minecraft:nether/use_lodestone", "minecraft:adventure/use_lodestone");
    }
}
