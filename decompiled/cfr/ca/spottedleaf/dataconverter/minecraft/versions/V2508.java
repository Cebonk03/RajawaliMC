/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2508 {
    private static final int VERSION = 2508;
    private static transient /* synthetic */ String peZYrzClDI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        HashMap<String, String> remap = new HashMap<String, String>(ImmutableMap.of("minecraft:warped_fungi", "minecraft:warped_fungus", "minecraft:crimson_fungi", "minecraft:crimson_fungus"));
        ConverterAbstractBlockRename.register(2508, remap::get);
        ConverterAbstractItemRename.register(2508, remap::get);
    }

    private V2508() {
    }
}

