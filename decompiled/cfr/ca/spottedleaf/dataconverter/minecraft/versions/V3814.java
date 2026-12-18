/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.attributes.ConverterAbstractOldAttributesRename;
import java.util.HashMap;
import java.util.Map;

public final class V3814 {
    private static final int VERSION = 3814;
    private static transient /* synthetic */ String OYroUSOyFM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        HashMap<String, String> renames = new HashMap<String, String>(Map.of("minecraft:horse.jump_strength", "minecraft:generic.jump_strength"));
        ConverterAbstractOldAttributesRename.register(3814, renames::get);
    }

    private V3814() {
    }
}

