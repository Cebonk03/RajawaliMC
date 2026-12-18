/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.poi.ConverterAbstractPOIRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2209 {
    private static final int VERSION = 2209;
    private static transient /* synthetic */ String MEpPASQXgn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        HashMap<String, String> renamedIds = new HashMap<String, String>(ImmutableMap.of("minecraft:bee_hive", "minecraft:beehive"));
        ConverterAbstractBlockRename.register(2209, renamedIds::get);
        ConverterAbstractItemRename.register(2209, renamedIds::get);
        ConverterAbstractPOIRename.register(2209, renamedIds::get);
    }

    private V2209() {
    }
}

