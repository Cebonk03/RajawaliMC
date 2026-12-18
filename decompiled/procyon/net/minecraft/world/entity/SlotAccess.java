// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

public interface SlotAccess
{
    ItemStack get();
    
    boolean set(final ItemStack p0);
    
    default SlotAccess of(final Supplier<ItemStack> getter, final Consumer<ItemStack> setter) {
        return new SlotAccess() {
            @Override
            public ItemStack get() {
                return getter.get();
            }
            
            @Override
            public boolean set(final ItemStack carried) {
                setter.accept(carried);
                return true;
            }
        };
    }
    
    default SlotAccess forEquipmentSlot(final LivingEntity entity, final EquipmentSlot slot, final Predicate<ItemStack> stackFilter) {
        return new SlotAccess() {
            @Override
            public ItemStack get() {
                return entity.getItemBySlot(slot);
            }
            
            @Override
            public boolean set(final ItemStack carried) {
                if (!stackFilter.test(carried)) {
                    return false;
                }
                entity.setItemSlot(slot, carried);
                return true;
            }
        };
    }
    
    default SlotAccess forEquipmentSlot(final LivingEntity entity, final EquipmentSlot slot) {
        return forEquipmentSlot(entity, slot, stack -> true);
    }
    
    default SlotAccess forListElement(final List<ItemStack> items, final int slotIndex) {
        return new SlotAccess() {
            @Override
            public ItemStack get() {
                return items.get(slotIndex);
            }
            
            @Override
            public boolean set(final ItemStack carried) {
                items.set(slotIndex, carried);
                return true;
            }
        };
    }
}
