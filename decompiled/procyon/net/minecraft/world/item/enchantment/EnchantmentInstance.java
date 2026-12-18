// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import net.minecraft.core.Holder;

record EnchantmentInstance(Holder<Enchantment> enchantment, int level) {
    public int weight() {
        return this.enchantment().value().getWeight();
    }
}
