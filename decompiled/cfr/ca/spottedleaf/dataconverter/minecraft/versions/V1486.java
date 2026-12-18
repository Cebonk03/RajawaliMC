/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V1486 {
    private static final int VERSION = 1486;
    public static final Map<String, String> RENAMED_ENTITY_IDS = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:salmon_mob", "minecraft:salmon").put("minecraft:cod_mob", "minecraft:cod").build());
    public static final Map<String, String> RENAMED_ITEM_IDS = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:salmon_mob_spawn_egg", "minecraft:salmon_spawn_egg").put("minecraft:cod_mob_spawn_egg", "minecraft:cod_spawn_egg").build());
    private static transient /* synthetic */ String aVAAIIBsiq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.copyWalkers(1486, "minecraft:cod_mob", "minecraft:cod");
        MCTypeRegistry.ENTITY.copyWalkers(1486, "minecraft:salmon_mob", "minecraft:salmon");
        ConverterAbstractEntityRename.register(1486, RENAMED_ENTITY_IDS::get);
        ConverterAbstractItemRename.register(1486, RENAMED_ITEM_IDS::get);
    }

    private V1486() {
    }
}

