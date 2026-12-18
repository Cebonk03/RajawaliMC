/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;

public final class V2688 {
    private static final int VERSION = 2688;
    private static transient /* synthetic */ String kfrNCFHGqQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(2688, "minecraft:glow_item_frame", new DataWalkerItems("Item"));
    }

    private V2688() {
    }
}

