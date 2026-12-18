/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V1928 {
    private static final int VERSION = 1928;
    private static transient /* synthetic */ String tlRqtUCqRh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractEntityRename.register(1928, new HashMap<String, String>(ImmutableMap.of("minecraft:illager_beast", "minecraft:ravager"))::get);
        ConverterAbstractItemRename.register(1928, new HashMap<String, String>(ImmutableMap.of("minecraft:illager_beast_spawn_egg", "minecraft:ravager_spawn_egg"))::get);
    }

    private V1928() {
    }
}

