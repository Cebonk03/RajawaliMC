/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity;

import com.mojang.serialization.Codec;
import com.universeprojects.util.ChangeSubscriber;
import com.universeprojects.util.EquipmentInfo;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public class EntityEquipment
implements EquipmentInfo,
ChangeSubscriber.CountChangeSubscriber<ItemStack> {
    public static final Codec<EntityEquipment> CODEC = Codec.unboundedMap(EquipmentSlot.CODEC, ItemStack.CODEC).xmap(map -> {
        EnumMap<EquipmentSlot, ItemStack> map1 = new EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);
        map1.putAll((Map<EquipmentSlot, ItemStack>)map);
        return new EntityEquipment(map1);
    }, entityEquipment -> {
        EnumMap<EquipmentSlot, ItemStack> map = new EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);
        int len = entityEquipment.items.length;
        for (int itr = 0; itr < len; ++itr) {
            ItemStack itemStack = entityEquipment.items[itr];
            if (itemStack.isEmpty()) continue;
            map.put(EquipmentSlot.VALUES[itr], itemStack);
        }
        return map;
    });
    public final ItemStack[] items = new ItemStack[EquipmentSlot.VALUES.length];
    boolean shouldTickEnchantments = false;
    ItemStack recheckEnchantmentForStack = null;
    boolean hasUnsentEquipmentChanges = true;
    private static transient /* synthetic */ String ZyQfEzGEDa = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean shouldTickEnchantments() {
        this.processScheduledEnchantmentCheck(null);
        return this.shouldTickEnchantments;
    }

    @Override
    public boolean hasUnsentEquipmentChanges() {
        return this.hasUnsentEquipmentChanges;
    }

    @Override
    public void onEquipmentChangesSent() {
        this.hasUnsentEquipmentChanges = false;
    }

    private void onClear() {
        this.shouldTickEnchantments = false;
        this.recheckEnchantmentForStack = null;
        this.hasUnsentEquipmentChanges = true;
        for (ItemStack oldStack : this.items) {
            if (oldStack.isEmpty()) continue;
            oldStack.unsubscribeWithData(this, 0);
        }
    }

    private void onEquipmentReplaced(ItemStack oldStack, ItemStack newStack) {
        if (!this.shouldTickEnchantments) {
            if (this.recheckEnchantmentForStack == oldStack) {
                this.recheckEnchantmentForStack = null;
            }
            this.shouldTickEnchantments = EntityEquipment.stackHasTickableEnchantment(newStack);
        }
        this.hasUnsentEquipmentChanges = true;
        if (!oldStack.isEmpty()) {
            oldStack.unsubscribeWithData(this, 0);
        }
        if (!newStack.isEmpty()) {
            newStack.subscribe(this, 0);
        }
    }

    private static boolean stackHasTickableEnchantment(ItemStack stack) {
        ItemEnchantments enchantments;
        if (!stack.isEmpty() && (enchantments = stack.get(DataComponents.ENCHANTMENTS)) != null && !enchantments.isEmpty()) {
            for (Holder<Enchantment> enchantmentEntry : enchantments.keySet()) {
                if (enchantmentEntry.value().getEffects(EnchantmentEffectComponents.TICK).isEmpty()) continue;
                return true;
            }
        }
        return false;
    }

    @Override
    public void notify(ItemStack publisher, int zero) {
        this.hasUnsentEquipmentChanges = true;
        if (!this.shouldTickEnchantments) {
            this.processScheduledEnchantmentCheck(publisher);
            this.scheduleEnchantmentCheck(publisher);
        }
    }

    private void scheduleEnchantmentCheck(ItemStack toCheck) {
        this.recheckEnchantmentForStack = toCheck;
    }

    private void processScheduledEnchantmentCheck(ItemStack ignoredStack) {
        if (this.recheckEnchantmentForStack != null && this.recheckEnchantmentForStack != ignoredStack) {
            this.shouldTickEnchantments = EntityEquipment.stackHasTickableEnchantment(this.recheckEnchantmentForStack);
            this.recheckEnchantmentForStack = null;
        }
    }

    @Override
    public void notifyCount(ItemStack publisher, int zero, int newCount) {
        if (newCount == 0) {
            publisher.unsubscribeWithData(this, zero);
        }
        this.onEquipmentReplaced(publisher, ItemStack.EMPTY);
    }

    @Override
    public void forceUnsubscribe(ItemStack publisher, int zero) {
        throw new UnsupportedOperationException();
    }

    private EntityEquipment(EnumMap<EquipmentSlot, ItemStack> items) {
        int len = this.items.length;
        for (int itr = 0; itr < len; ++itr) {
            this.items[itr] = ItemStack.EMPTY;
        }
        for (Map.Entry<EquipmentSlot, ItemStack> entry : items.entrySet()) {
            this.items[entry.getKey().ordinal()] = entry.getValue();
        }
    }

    public EntityEquipment() {
        int len = this.items.length;
        for (int itr = 0; itr < len; ++itr) {
            this.items[itr] = ItemStack.EMPTY;
        }
    }

    public ItemStack set(EquipmentSlot slot, ItemStack stack) {
        int index = slot.ordinal();
        ItemStack previous = this.items[index];
        this.onEquipmentReplaced(previous, stack);
        this.items[index] = stack;
        return previous;
    }

    public ItemStack get(EquipmentSlot slot) {
        return this.items[slot.ordinal()];
    }

    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (itemStack.isEmpty()) continue;
            return false;
        }
        return true;
    }

    public void tick(Entity entity) {
        for (EquipmentSlot slot : EquipmentSlot.VALUES) {
            ItemStack itemStack = this.items[slot.ordinal()];
            if (itemStack.isEmpty()) continue;
            itemStack.inventoryTick(entity.level(), entity, slot);
        }
    }

    public void setAll(EntityEquipment equipment) {
        this.onClear();
        int len = this.items.length;
        for (int itr = 0; itr < len; ++itr) {
            ItemStack newStack;
            this.items[itr] = newStack = equipment.items[itr];
            if (newStack.isEmpty()) continue;
            if (!this.shouldTickEnchantments) {
                this.shouldTickEnchantments = EntityEquipment.stackHasTickableEnchantment(newStack);
            }
            if (newStack.isEmpty()) continue;
            newStack.subscribe(this, 0);
        }
    }

    public void dropAll(LivingEntity entity) {
        for (ItemStack itemStack : this.items) {
            entity.drop(itemStack, true, false);
        }
        this.clear();
    }

    public void clear() {
        this.onClear();
        int len = this.items.length;
        for (int itr = 0; itr < len; ++itr) {
            this.items[itr] = ItemStack.EMPTY;
        }
    }

    public boolean has(EquipmentSlot slot) {
        return this.items[slot.ordinal()] != ItemStack.EMPTY;
    }
}

