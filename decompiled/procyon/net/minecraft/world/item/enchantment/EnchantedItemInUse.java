// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import net.minecraft.world.item.Item;
import java.util.function.Consumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

record EnchantedItemInUse(ItemStack itemStack, EquipmentSlot inSlot, LivingEntity owner, Consumer<Item> onBreak) {
    public EnchantedItemInUse(final ItemStack itemStack, final EquipmentSlot inSlot, final LivingEntity owner) {
        this(itemStack, inSlot, owner, item -> owner.onEquippedItemBroken(item, inSlot));
    }
}
