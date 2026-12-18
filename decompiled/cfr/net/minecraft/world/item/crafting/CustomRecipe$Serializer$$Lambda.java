/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import java.util.function.Function;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;

final class CustomRecipe$Serializer$$Lambda
implements Function {
    private final CustomRecipe.Serializer.Factory arg$1;
    private static transient /* synthetic */ String PjIgVLxuiV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CustomRecipe$Serializer$$Lambda(CustomRecipe.Serializer.Factory factory) {
        this.arg$1 = factory;
    }

    public Object apply(Object object) {
        return this.arg$1.create((CraftingBookCategory)object);
    }
}

