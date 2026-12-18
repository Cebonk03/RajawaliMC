/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V1487 {
    private static final int VERSION = 1487;
    private static transient /* synthetic */ String DosnfzUdAs = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        HashMap<String, String> remap = new HashMap<String, String>(ImmutableMap.of("minecraft:prismarine_bricks_slab", "minecraft:prismarine_brick_slab", "minecraft:prismarine_bricks_stairs", "minecraft:prismarine_brick_stairs"));
        ConverterAbstractItemRename.register(1487, remap::get);
        ConverterAbstractBlockRename.register(1487, remap::get);
    }

    private V1487() {
    }
}

