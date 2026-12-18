/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2717 {
    private static final int VERSION = 2717;
    private static transient /* synthetic */ String HPORTZZZCl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        HashMap<String, String> rename = new HashMap<String, String>(ImmutableMap.of("minecraft:azalea_leaves_flowers", "minecraft:flowering_azalea_leaves"));
        ConverterAbstractItemRename.register(2717, rename::get);
        ConverterAbstractBlockRename.register(2717, rename::get);
    }

    private V2717() {
    }
}

