/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.entity.ConverterEntityToVariant;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public final class V3087 {
    private static final int VERSION = 3087;
    private static final Int2ObjectOpenHashMap<String> FROG_ID_CONVERSION = new Int2ObjectOpenHashMap();
    private static transient /* synthetic */ String QNgvHqqYwJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addConverterForId("minecraft:frog", new ConverterEntityToVariant(3087, "Variant", FROG_ID_CONVERSION::get));
    }

    private V3087() {
    }

    static {
        FROG_ID_CONVERSION.put(0, "minecraft:temperate");
        FROG_ID_CONVERSION.put(1, "minecraft:warm");
        FROG_ID_CONVERSION.put(2, "minecraft:cold");
    }
}

