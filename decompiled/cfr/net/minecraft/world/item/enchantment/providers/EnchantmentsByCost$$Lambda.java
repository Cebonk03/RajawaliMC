/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.providers;

import java.util.function.BiFunction;
import net.minecraft.core.HolderSet;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.enchantment.providers.EnchantmentsByCost;

final class EnchantmentsByCost$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String CkYHtrifPS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantmentsByCost$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new EnchantmentsByCost((HolderSet)object, (IntProvider)object2);
    }
}

