/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function4;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;

final class SmithingTrimRecipe$Serializer$$Lambda
implements Function4 {
    private static transient /* synthetic */ String LXGmoUQRRV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SmithingTrimRecipe$Serializer$$Lambda() {
    }

    public Object apply(Object object, Object object2, Object object3, Object object4) {
        return new SmithingTrimRecipe((Ingredient)object, (Ingredient)object2, (Ingredient)object3, (Holder)object4);
    }
}

