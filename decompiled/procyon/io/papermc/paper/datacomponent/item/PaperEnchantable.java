// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import org.bukkit.craftbukkit.util.Handleable;

record PaperEnchantable(net.minecraft.world.item.enchantment.Enchantable impl) implements Enchantable, Handleable<net.minecraft.world.item.enchantment.Enchantable> {
    @Override
    public net.minecraft.world.item.enchantment.Enchantable getHandle() {
        return this.impl;
    }
    
    @Override
    public int value() {
        return this.impl.value();
    }
}
