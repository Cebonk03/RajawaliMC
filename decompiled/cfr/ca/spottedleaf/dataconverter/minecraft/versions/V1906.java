/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.versions.V1458;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;

public final class V1906 {
    private static final int VERSION = 1906;
    private static transient /* synthetic */ String YruBsqMuYI = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        V1458.namedInventory(1906, "minecraft:barrel");
        V1458.namedInventory(1906, "minecraft:smoker");
        V1458.namedInventory(1906, "minecraft:blast_furnace");
        MCTypeRegistry.TILE_ENTITY.addWalker(1906, "minecraft:lectern", new DataWalkerItems("Book"));
    }

    private V1906() {
    }
}

