/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterAbstractEntityRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2509 {
    private static final int VERSION = 2509;
    private static transient /* synthetic */ String cxpLFkuIaz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractItemRename.register(2509, new HashMap<String, String>(ImmutableMap.of("minecraft:zombie_pigman_spawn_egg", "minecraft:zombified_piglin_spawn_egg"))::get);
        ConverterAbstractEntityRename.register(2509, new HashMap<String, String>(ImmutableMap.of("minecraft:zombie_pigman", "minecraft:zombified_piglin"))::get);
    }

    private V2509() {
    }
}

