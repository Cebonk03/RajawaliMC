/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting.display;

import java.util.function.Function;
import net.minecraft.world.item.crafting.display.RecipeDisplay;

final class RecipeDisplay$$Lambda
implements Function {
    private static transient /* synthetic */ String ZbkxFJSgdP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecipeDisplay$$Lambda() {
    }

    public Object apply(Object object) {
        return ((RecipeDisplay.Type)object).streamCodec();
    }
}

