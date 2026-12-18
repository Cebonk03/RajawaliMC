/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function5;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.TransmuteRecipe;
import net.minecraft.world.item.crafting.TransmuteResult;

final class TransmuteRecipe$Serializer$$Lambda
implements Function5 {
    private static transient /* synthetic */ String IpNmMYNQnr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private TransmuteRecipe$Serializer$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5) {
        return new TransmuteRecipe((String)object, (CraftingBookCategory)object2, (Ingredient)object3, (Ingredient)object4, (TransmuteResult)object5);
    }
}

