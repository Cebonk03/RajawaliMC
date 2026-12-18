/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Function6;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;

final class AbstractCookingRecipe$Serializer$$Lambda
implements Function6 {
    private final AbstractCookingRecipe.Factory arg$1;
    private static transient /* synthetic */ String XGjufNIqXQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private AbstractCookingRecipe$Serializer$$Lambda(AbstractCookingRecipe.Factory factory) {
        this.arg$1 = factory;
    }

    public Object apply(Object object, Object object2, Object object3, Object object4, Object object5, Object object6) {
        return this.arg$1.create((String)object, (CookingBookCategory)object2, (Ingredient)object3, (ItemStack)object4, ((Float)object5).floatValue(), (Integer)object6);
    }
}

