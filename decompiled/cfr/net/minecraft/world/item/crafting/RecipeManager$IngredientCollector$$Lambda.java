/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.item.crafting.Ingredient;

final class RecipeManager$IngredientCollector$$Lambda
implements Consumer {
    private final List arg$1;
    private static transient /* synthetic */ String GszVOSUwEJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecipeManager$IngredientCollector$$Lambda(List list) {
        this.arg$1 = list;
    }

    public void accept(Object object) {
        boolean bl = this.arg$1.add((Ingredient)object);
    }
}

