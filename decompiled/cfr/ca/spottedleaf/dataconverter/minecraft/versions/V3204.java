/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;

public final class V3204 {
    private static final int VERSION = 3204;
    private static transient /* synthetic */ String OpGaBHeYCu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(3204, "minecraft:chiseled_bookshelf", new DataWalkerItemLists("Items"));
    }

    private V3204() {
    }
}

