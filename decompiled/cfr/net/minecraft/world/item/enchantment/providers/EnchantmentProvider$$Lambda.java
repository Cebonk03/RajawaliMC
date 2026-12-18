/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment.providers;

import java.util.function.Function;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;

final class EnchantmentProvider$$Lambda
implements Function {
    private static transient /* synthetic */ String AEUaLOKuWu = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private EnchantmentProvider$$Lambda() {
    }

    public Object apply(Object object) {
        return ((EnchantmentProvider)object).codec();
    }
}

