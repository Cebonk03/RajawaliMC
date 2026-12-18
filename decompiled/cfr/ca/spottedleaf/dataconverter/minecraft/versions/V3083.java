/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.game_event.GameEventListenerWalker;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItemLists;

public final class V3083 {
    private static final int VERSION = 3083;
    private static transient /* synthetic */ String iDRmHgDkSi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(3083, "minecraft:allay", new DataWalkerItemLists("Inventory"));
        MCTypeRegistry.ENTITY.addWalker(3083, "minecraft:allay", new GameEventListenerWalker());
    }

    private V3083() {
    }
}

