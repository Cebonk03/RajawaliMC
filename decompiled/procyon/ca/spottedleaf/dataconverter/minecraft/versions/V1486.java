// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.minecraft.versions;

import java.util.HashMap;
import com.google.common.collect.ImmutableMap;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.function.Function;
import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import java.util.Objects;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.Map;

public final class V1486
{
    private static final int VERSION = 1486;
    public static final Map<String, String> RENAMED_ENTITY_IDS;
    public static final Map<String, String> RENAMED_ITEM_IDS;
    
    public static void register() {
        MCTypeRegistry.ENTITY.copyWalkers(1486, "minecraft:cod_mob", "minecraft:cod");
        MCTypeRegistry.ENTITY.copyWalkers(1486, "minecraft:salmon_mob", "minecraft:salmon");
        final int version = 1486;
        final Map<String, String> renamed_ENTITY_IDS = V1486.RENAMED_ENTITY_IDS;
        Objects.requireNonNull(renamed_ENTITY_IDS);
        ConverterAbstractEntityRename.register(version, (Function<String, String>)renamed_ENTITY_IDS::get);
        final int version2 = 1486;
        final Map<String, String> renamed_ITEM_IDS = V1486.RENAMED_ITEM_IDS;
        Objects.requireNonNull(renamed_ITEM_IDS);
        ConverterAbstractItemRename.register(version2, (Function<String, String>)renamed_ITEM_IDS::get);
    }
    
    private V1486() {
    }
    
    static {
        RENAMED_ENTITY_IDS = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:salmon_mob", "minecraft:salmon").put("minecraft:cod_mob", "minecraft:cod").build());
        RENAMED_ITEM_IDS = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:salmon_mob_spawn_egg", "minecraft:salmon_spawn_egg").put("minecraft:cod_mob_spawn_egg", "minecraft:cod_spawn_egg").build());
    }
}
