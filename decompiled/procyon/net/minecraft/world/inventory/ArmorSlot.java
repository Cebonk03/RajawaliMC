// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

class ArmorSlot extends Slot
{
    private final LivingEntity owner;
    private final EquipmentSlot slot;
    private final Identifier emptyIcon;
    
    public ArmorSlot(final Container container, final LivingEntity owner, final EquipmentSlot slot, final int slotIndex, final int x, final int y, final Identifier emptyIcon) {
        super(container, slotIndex, x, y);
        this.owner = owner;
        this.slot = slot;
        this.emptyIcon = emptyIcon;
    }
    
    @Override
    public void setByPlayer(final ItemStack newStack, final ItemStack oldStack) {
        this.owner.onEquipItem(this.slot, oldStack, newStack);
        super.setByPlayer(newStack, oldStack);
    }
    
    @Override
    public int getMaxStackSize() {
        return 1;
    }
    
    @Override
    public boolean mayPlace(final ItemStack stack) {
        return this.owner.isEquippableInSlot(stack, this.slot);
    }
    
    @Override
    public boolean isActive() {
        return this.owner.canUseSlot(this.slot);
    }
    
    @Override
    public boolean mayPickup(final Player player) {
        final ItemStack item = this.getItem();
        return (item.isEmpty() || player.isCreative() || !EnchantmentHelper.has(item, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) && super.mayPickup(player);
    }
    
    @Override
    public Identifier getNoItemIcon() {
        return this.emptyIcon;
    }
}
