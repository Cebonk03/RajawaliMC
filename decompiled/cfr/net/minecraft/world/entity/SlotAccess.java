/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface SlotAccess {
    public ItemStack get();

    public boolean set(ItemStack var1);

    public static SlotAccess of(final Supplier<ItemStack> getter, final Consumer<ItemStack> setter) {
        return new SlotAccess(){
            private static transient /* synthetic */ String kIxQmMyRde = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public ItemStack get() {
                return (ItemStack)getter.get();
            }

            @Override
            public boolean set(ItemStack carried) {
                setter.accept(carried);
                return true;
            }
        };
    }

    public static SlotAccess forEquipmentSlot(final LivingEntity entity, final EquipmentSlot slot, final Predicate<ItemStack> stackFilter) {
        return new SlotAccess(){
            private static transient /* synthetic */ String CKMbCqkJuS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public ItemStack get() {
                return entity.getItemBySlot(slot);
            }

            @Override
            public boolean set(ItemStack carried) {
                if (!stackFilter.test(carried)) {
                    return false;
                }
                entity.setItemSlot(slot, carried);
                return true;
            }
        };
    }

    public static SlotAccess forEquipmentSlot(LivingEntity entity, EquipmentSlot slot) {
        return SlotAccess.forEquipmentSlot(entity, slot, stack -> true);
    }

    public static SlotAccess forListElement(final List<ItemStack> items, final int slotIndex) {
        return new SlotAccess(){
            private static transient /* synthetic */ String RAWLBCyHLU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            public ItemStack get() {
                return (ItemStack)items.get(slotIndex);
            }

            @Override
            public boolean set(ItemStack carried) {
                items.set(slotIndex, carried);
                return true;
            }
        };
    }
}

