/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3938 {
    private static final int VERSION = 3938;
    private static transient /* synthetic */ String jChBSKDiRw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static void registerArrow(String id) {
        MCTypeRegistry.ENTITY.addWalker(3938, id, new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "inBlockState"));
        MCTypeRegistry.ENTITY.addWalker(3938, id, new DataWalkerItems("item", "weapon"));
    }

    public static void register() {
        V3938.registerArrow("minecraft:spectral_arrow");
        V3938.registerArrow("minecraft:arrow");
    }

    private V3938() {
    }
}

