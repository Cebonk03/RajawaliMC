/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;

public final class V4070 {
    private static final int VERSION = 4070;
    private static transient /* synthetic */ String HJkvCAdDpa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private static void registerChestBoat(String id) {
        MCTypeRegistry.ENTITY.addWalker(4070, id, new DataWalkerItemLists("Items"));
    }

    public static void register() {
        V4070.registerChestBoat("minecraft:pale_oak_chest_boat");
    }

    private V4070() {
    }
}

