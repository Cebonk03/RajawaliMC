/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import java.util.function.Function;
import net.minecraft.world.item.crafting.RecipeSerializer;

final class Recipe$$Lambda
implements Function {
    private static transient /* synthetic */ String LvEPFFfgUb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private Recipe$$Lambda() {
    }

    public Object apply(Object object) {
        return ((RecipeSerializer)object).streamCodec();
    }
}

