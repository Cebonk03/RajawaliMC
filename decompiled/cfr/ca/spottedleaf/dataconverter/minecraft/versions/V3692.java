/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.HashMap;
import java.util.Map;

public final class V3692 {
    private static final int VERSION = 3692;
    private static final Map<String, String> GRASS_RENAME = new HashMap<String, String>(Map.of("minecraft:grass", "minecraft:short_grass"));
    private static transient /* synthetic */ String cTudMgOKMq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractBlockRename.register(3692, GRASS_RENAME::get);
        ConverterAbstractItemRename.register(3692, GRASS_RENAME::get);
    }

    private V3692() {
    }
}

