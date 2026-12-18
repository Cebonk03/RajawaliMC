/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function4;
import java.util.Optional;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.crafting.TransmuteResult;

final class SmithingTransformRecipe$Serializer$$Lambda
implements Function4 {
    private static transient /* synthetic */ String rCzJakDzpj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SmithingTransformRecipe$Serializer$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new SmithingTransformRecipe((Optional)object, (Ingredient)object2, (Optional)object3, (TransmuteResult)object4);
    }
}

