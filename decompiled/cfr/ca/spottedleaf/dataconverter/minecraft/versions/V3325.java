/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.walkers.generic.DataWalkerTypePaths;
import ca.spottedleaf.dataconverter.minecraft.walkers.itemstack.DataWalkerItems;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V3325 {
    private static final int VERSION = 3325;
    private static transient /* synthetic */ String nTlcxxrNbO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register() {
        MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:item_display", new DataWalkerItems("item"));
        MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:block_display", new DataWalkerTypePaths<MapType, MapType>(MCTypeRegistry.BLOCK_STATE, "block_state"));
        MCTypeRegistry.ENTITY.addWalker(3325, "minecraft:text_display", new DataWalkerTypePaths<Object, Object>(MCTypeRegistry.TEXT_COMPONENT, "text"));
    }

    private V3325() {
    }
}

