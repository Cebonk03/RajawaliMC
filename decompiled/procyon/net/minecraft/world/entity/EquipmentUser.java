// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.item.ItemStack;

public interface EquipmentUser
{
    void setItemSlot(final EquipmentSlot p0, final ItemStack p1);
    
    ItemStack getItemBySlot(final EquipmentSlot p0);
    
    void setDropChance(final EquipmentSlot p0, final float p1);
    
    default void equip(final EquipmentTable equipmentTable, final LootParams params) {
        this.equip(equipmentTable.lootTable(), params, equipmentTable.slotDropChances());
    }
    
    default void equip(final ResourceKey<LootTable> equipmentLootTable, final LootParams params, final Map<EquipmentSlot, Float> slotDropChances) {
        this.equip(equipmentLootTable, params, 0L, slotDropChances);
    }
    
    default void equip(final ResourceKey<LootTable> equipmentLootTable, final LootParams params, final long seed, final Map<EquipmentSlot, Float> slotDropChances) {
        final LootTable lootTable = params.getLevel().getServer().reloadableRegistries().getLootTable(equipmentLootTable);
        if (lootTable != LootTable.EMPTY) {
            final List<ItemStack> randomItems = lootTable.getRandomItems(params, seed);
            final List<EquipmentSlot> list = new ArrayList<EquipmentSlot>();
            for (final ItemStack itemStack : randomItems) {
                final EquipmentSlot equipmentSlot = this.resolveSlot(itemStack, list);
                if (equipmentSlot != null) {
                    final ItemStack itemStack2 = equipmentSlot.limit(itemStack);
                    this.setItemSlot(equipmentSlot, itemStack2);
                    final Float _float = slotDropChances.get(equipmentSlot);
                    if (_float != null) {
                        this.setDropChance(equipmentSlot, _float);
                    }
                    list.add(equipmentSlot);
                }
            }
        }
    }
    
    default EquipmentSlot resolveSlot(final ItemStack stack, final List<EquipmentSlot> excludedSlots) {
        if (stack.isEmpty()) {
            return null;
        }
        final Equippable equippable = stack.get((DataComponentType<? extends Equippable>)DataComponents.EQUIPPABLE);
        if (equippable != null) {
            final EquipmentSlot equipmentSlot = equippable.slot();
            if (!excludedSlots.contains(equipmentSlot)) {
                return equipmentSlot;
            }
        }
        else if (!excludedSlots.contains(EquipmentSlot.MAINHAND)) {
            return EquipmentSlot.MAINHAND;
        }
        return null;
    }
}
