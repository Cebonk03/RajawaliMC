/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerListPaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;

public final class V3327 {
    private static final int VERSION = 3327;
    private static transient /* synthetic */ String roBUIOUSOY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(3327, "minecraft:decorated_pot", new DataWalkerListPaths<Object, Object>(MCTypeRegistry.ITEM_NAME, "shards"));
        MCTypeRegistry.TILE_ENTITY.addWalker(3327, "minecraft:decorated_pot", new DataWalkerItems("item"));
        MCTypeRegistry.TILE_ENTITY.addWalker(3327, "minecraft:suspicious_sand", new DataWalkerItems("item"));
    }

    private V3327() {
    }
}

