/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V1800 {
    private static final int VERSION = 1800;
    public static final Map<String, String> RENAMED_ITEM_IDS = new HashMap<String, String>(ImmutableMap.builder().put("minecraft:cactus_green", "minecraft:green_dye").put("minecraft:rose_red", "minecraft:red_dye").put("minecraft:dandelion_yellow", "minecraft:yellow_dye").build());
    private static transient /* synthetic */ String mSMlYqvasI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractItemRename.register(1800, RENAMED_ITEM_IDS::get);
        MCTypeRegistry.ENTITY.addWalker(1800, "minecraft:pillager", new DataWalkerItemLists("Inventory"));
    }

    private V1800() {
    }
}

