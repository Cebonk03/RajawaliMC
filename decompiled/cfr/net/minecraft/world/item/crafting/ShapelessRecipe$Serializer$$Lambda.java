/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function4;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.ShapelessRecipe;

final class ShapelessRecipe$Serializer$$Lambda
implements Function4 {
    private static transient /* synthetic */ String WYCvhTaReY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private ShapelessRecipe$Serializer$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new ShapelessRecipe((String)object, (CraftingBookCategory)object2, (ItemStack)object3, (List)object4);
    }
}

