/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import java.util.HashMap;
import java.util.Map;

public final class V3800 {
    private static final int VERSION = 3800;
    private static transient /* synthetic */ String terZMqgTMp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        HashMap<String, String> renames = new HashMap<String, String>(Map.of("minecraft:scute", "minecraft:turtle_scute"));
        ConverterAbstractItemRename.register(3800, renames::get);
    }

    private V3800() {
    }
}

