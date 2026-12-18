/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.enchantment;

import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;

public record EnchantmentInstance(Holder<Enchantment> enchantment, int level) {
    private static transient /* synthetic */ String DMGLcJTYkN = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public int weight() {
        return this.enchantment().value().getWeight();
    }
}

