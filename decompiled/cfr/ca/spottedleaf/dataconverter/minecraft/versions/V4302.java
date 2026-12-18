/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerListPaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;

public final class V4302 {
    private static final int VERSION = 4302;
    private static transient /* synthetic */ String mIIZANEGxD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.TILE_ENTITY.addWalker(4302, "minecraft:test_instance_block", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, "data"));
        MCTypeRegistry.TILE_ENTITY.addWalker(4302, "minecraft:test_instance_block", new DataWalkerListPaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, "errors"));
    }

    private V4302() {
    }
}

