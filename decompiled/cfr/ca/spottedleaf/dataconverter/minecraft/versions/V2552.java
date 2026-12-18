/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.helpers.ConverterAbstractStringValueTypeRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;

public final class V2552 {
    private static final int VERSION = 2552;
    private static transient /* synthetic */ String RhNaSRBplS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        ConverterAbstractStringValueTypeRename.register(2552, MCTypeRegistry.BIOME, new HashMap<String, String>(ImmutableMap.of("minecraft:nether", "minecraft:nether_wastes"))::get);
    }

    private V2552() {
    }
}

