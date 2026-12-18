// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.inventory.ItemType;
import io.papermc.paper.registry.set.RegistryKeySet;
import org.bukkit.craftbukkit.util.Handleable;

record PaperRepairable(net.minecraft.world.item.enchantment.Repairable impl) implements Repairable, Handleable<net.minecraft.world.item.enchantment.Repairable> {
    @Override
    public net.minecraft.world.item.enchantment.Repairable getHandle() {
        return this.impl;
    }
    
    @Override
    public RegistryKeySet<ItemType> types() {
        return PaperRegistrySets.convertToApi(RegistryKey.ITEM, this.impl.items());
    }
}
