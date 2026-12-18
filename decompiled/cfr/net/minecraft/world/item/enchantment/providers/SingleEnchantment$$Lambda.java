/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.providers;

import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.item.enchantment.providers.SingleEnchantment;

final class SingleEnchantment$$Lambda
implements BiFunction {
    private static transient /* synthetic */ String vkChMiCopk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private SingleEnchantment$$Lambda() {
    }

    public Object apply(Object object, Object object2) {
        return new SingleEnchantment((Holder)object, (IntProvider)object2);
    }
}

