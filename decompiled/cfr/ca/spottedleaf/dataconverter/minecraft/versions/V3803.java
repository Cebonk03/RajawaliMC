/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.itemstack.ConverterEnchantmentsRename;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import java.util.HashMap;
import java.util.Map;

public final class V3803 {
    private static final int VERSION = 3803;
    private static transient /* synthetic */ String oQdNGJByyX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        HashMap<String, String> renames = new HashMap<String, String>(Map.of("minecraft:sweeping", "minecraft:sweeping_edge"));
        MCTypeRegistry.ITEM_STACK.addStructureConverter(new ConverterEnchantmentsRename(3803, renames::get));
    }

    private V3803() {
    }
}

