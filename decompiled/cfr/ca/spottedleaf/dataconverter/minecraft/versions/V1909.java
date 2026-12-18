/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;

public final class V1909 {
    private static final int VERSION = 1909;
    private static transient /* synthetic */ String OnBfzlnakK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(1909, "minecraft:jigsaw", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.FLAT_BLOCK_STATE, "final_state"));
    }

    private V1909() {
    }
}

