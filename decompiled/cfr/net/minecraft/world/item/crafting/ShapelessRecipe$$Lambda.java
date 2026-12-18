/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import java.util.function.Function;
import net.minecraft.world.item.crafting.Ingredient;

final class ShapelessRecipe$$Lambda
implements Function {
    private static transient /* synthetic */ String TvKshLqSgk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ShapelessRecipe$$Lambda() {
    }

    public Object apply(Object object) {
        return ((Ingredient)object).display();
    }
}

