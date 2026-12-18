/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleItemRecipe;

final class SingleItemRecipe$Serializer$$Lambda
implements Function3 {
    private final SingleItemRecipe.Factory arg$1;
    private static transient /* synthetic */ String ErcQXTpXVY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SingleItemRecipe$Serializer$$Lambda(SingleItemRecipe.Factory factory) {
        this.arg$1 = factory;
    }

    public Object apply(Object object, Object object2, Object object3) {
        return this.arg$1.create((String)object, (Ingredient)object2, (ItemStack)object3);
    }
}

