/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.chunk.ConverterRenameStatus;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.HashMap;
import java.util.Map;

public final class V3450 {
    private static final int VERSION = 3450;
    private static transient /* synthetic */ String WGPWizRJQL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.CHUNK.addStructureConverter(new ConverterRenameStatus(3450, new HashMap<String, String>(Map.of("minecraft:liquid_carvers", "minecraft:carvers", "minecraft:heightmaps", "minecraft:spawn"))::get));
    }

    private V3450() {
    }
}

