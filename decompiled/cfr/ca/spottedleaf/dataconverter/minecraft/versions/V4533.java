/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;

public final class V4533 {
    private static final int VERSION = 4533;
    private static transient /* synthetic */ String mDLwYSPOkx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(4533, "minecraft:shelf", new DataWalkerItemLists("Items"));
    }

    private V4533() {
    }
}

