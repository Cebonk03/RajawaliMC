/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V1490 {
    private static final int VERSION = 1490;
    private static transient /* synthetic */ String BtzyzWiIrm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractBlockRename.register(1490, new HashMap<String, String>(ImmutableMap.of("minecraft:melon_block", "minecraft:melon"))::get);
        ConverterAbstractItemRename.register(1490, new HashMap<String, String>(ImmutableMap.of("minecraft:melon_block", "minecraft:melon", "minecraft:melon", "minecraft:melon_slice", "minecraft:speckled_melon", "minecraft:glistering_melon_slice"))::get);
    }

    private V1490() {
    }
}

