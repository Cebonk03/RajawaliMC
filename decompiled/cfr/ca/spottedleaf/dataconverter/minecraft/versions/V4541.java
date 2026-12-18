/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.HashMap;
import java.util.Map;

public final class V4541 {
    private static final int VERSION = 4541;
    private static final Map<String, String> CHAIN_RENAME = new HashMap<String, String>(Map.of("minecraft:chain", "minecraft:iron_chain"));
    private static transient /* synthetic */ String kJtYLRjmSU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractBlockRename.register(4541, CHAIN_RENAME::get);
        ConverterAbstractItemRename.register(4541, CHAIN_RENAME::get);
    }

    private V4541() {
    }
}

