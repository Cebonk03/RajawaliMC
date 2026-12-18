/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import java.util.function.ToIntFunction;
import net.minecraft.world.item.crafting.CraftingBookCategory;

final class CraftingBookCategory$$Lambda
implements ToIntFunction {
    private static transient /* synthetic */ String UkwqSiNuXU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftingBookCategory$$Lambda() {
    }

    public int applyAsInt(Object object) {
        return ((CraftingBookCategory)object).id();
    }
}

