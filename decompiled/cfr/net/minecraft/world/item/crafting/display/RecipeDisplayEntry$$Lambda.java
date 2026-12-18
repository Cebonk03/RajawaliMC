/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting.display;

import com.mojang.datafixers.util.Function5;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

final class RecipeDisplayEntry$$Lambda
implements Function5 {
    private static transient /* synthetic */ String UALcKYPBdL = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecipeDisplayEntry$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new RecipeDisplayEntry((RecipeDisplayId)object, (RecipeDisplay)object2, (OptionalInt)object3, (RecipeBookCategory)object4, (Optional)object5);
    }
}

