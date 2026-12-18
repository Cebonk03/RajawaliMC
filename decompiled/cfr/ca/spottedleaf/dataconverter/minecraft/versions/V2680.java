/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2680 {
    private static final int VERSION = 2680;
    private static transient /* synthetic */ String HYyVVBZoKL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractItemRename.register(2680, new HashMap<String, String>(ImmutableMap.of("minecraft:grass_path", "minecraft:dirt_path"))::get);
        ConverterAbstractBlockRename.register(2680, new HashMap<String, String>(ImmutableMap.of("minecraft:grass_path", "minecraft:dirt_path"))::get);
    }

    private V2680() {
    }
}

