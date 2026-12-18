/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import java.util.function.BiFunction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

final class RecipeHolder$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String fvffFdePKn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecipeHolder$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new RecipeHolder<Recipe>((ResourceKey)object, (Recipe)object2);
    }
}

