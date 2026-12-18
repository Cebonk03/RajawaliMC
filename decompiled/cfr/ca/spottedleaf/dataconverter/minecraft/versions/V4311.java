/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.advancements.ConverterAbstractAdvancementsRename;
import java.util.HashMap;
import java.util.Map;

public final class V4311 {
    private static final int VERSION = 4311;
    private static final Map<String, String> ADVANCEMENTS_RENAME = new HashMap<String, String>();
    private static transient /* synthetic */ String aeLrEcAPXI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractAdvancementsRename.register(4311, ADVANCEMENTS_RENAME::get);
    }

    private V4311() {
    }

    static {
        ADVANCEMENTS_RENAME.put("minecraft:nether/use_lodestone", "minecraft:adventure/use_lodestone");
    }
}

