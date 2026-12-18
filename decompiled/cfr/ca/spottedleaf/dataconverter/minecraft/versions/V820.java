/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V820 {
    private static final int VERSION = 820;
    private static transient /* synthetic */ String GhaQhfPWkn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractItemRename.register(820, new HashMap<String, String>(ImmutableMap.of("minecraft:totem", "minecraft:totem_of_undying"))::get);
    }

    private V820() {
    }
}

