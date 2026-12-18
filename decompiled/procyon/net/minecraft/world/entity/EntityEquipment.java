// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import java.util.Map;
import java.util.EnumMap;
import java.util.Iterator;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.ItemStack;
import com.universeprojects.util.ChangeSubscriber;
import com.universeprojects.util.EquipmentInfo;

public class EntityEquipment implements EquipmentInfo, ChangeSubscriber.CountChangeSubscriber<ItemStack>
{
    public static final Codec<EntityEquipment> CODEC;
    public final ItemStack[] items;
    boolean shouldTickEnchantments;
    ItemStack recheckEnchantmentForStack;
    boolean hasUnsentEquipmentChanges;
    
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
        for (final ItemStack oldStack : this.items) {
            if (!oldStack.isEmpty()) {
                oldStack.unsubscribeWithData(this, 0);
            }
        }
    }
    
    private void onEquipmentReplaced(final ItemStack oldStack, final ItemStack newStack) {
        if (!this.shouldTickEnchantments) {
            if (this.recheckEnchantmentForStack == oldStack) {
                this.recheckEnchantmentForStack = null;
            }
            this.shouldTickEnchantments = stackHasTickableEnchantment(newStack);
        }
        this.hasUnsentEquipmentChanges = true;
        if (!oldStack.isEmpty()) {
            oldStack.unsubscribeWithData(this, 0);
        }
        if (!newStack.isEmpty()) {
            newStack.subscribe(this, 0);
        }
    }
    
    private static boolean stackHasTickableEnchantment(final ItemStack stack) {
        if (!stack.isEmpty()) {
            final ItemEnchantments enchantments = stack.get((DataComponentType<? extends ItemEnchantments>)DataComponents.ENCHANTMENTS);
            if (enchantments != null && !enchantments.isEmpty()) {
                for (final Holder<Enchantment> enchantmentEntry : enchantments.keySet()) {
                    if (!enchantmentEntry.value().getEffects(EnchantmentEffectComponents.TICK).isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    @Override
    public void notify(final ItemStack publisher, final int zero) {
        this.hasUnsentEquipmentChanges = true;
        if (!this.shouldTickEnchantments) {
            this.processScheduledEnchantmentCheck(publisher);
            this.scheduleEnchantmentCheck(publisher);
        }
    }
    
    private void scheduleEnchantmentCheck(final ItemStack toCheck) {
        this.recheckEnchantmentForStack = toCheck;
    }
    
    private void processScheduledEnchantmentCheck(final ItemStack ignoredStack) {
        if (this.recheckEnchantmentForStack != null && this.recheckEnchantmentForStack != ignoredStack) {
            this.shouldTickEnchantments = stackHasTickableEnchantment(this.recheckEnchantmentForStack);
            this.recheckEnchantmentForStack = null;
        }
    }
    
    @Override
    public void notifyCount(final ItemStack publisher, final int zero, final int newCount) {
        if (newCount == 0) {
            publisher.unsubscribeWithData(this, zero);
        }
        this.onEquipmentReplaced(publisher, ItemStack.EMPTY);
    }
    
    @Override
    public void forceUnsubscribe(final ItemStack publisher, final int zero) {
        throw new UnsupportedOperationException();
    }
    
    private EntityEquipment(final EnumMap<EquipmentSlot, ItemStack> items) {
        this.items = new ItemStack[EquipmentSlot.VALUES.length];
        this.shouldTickEnchantments = false;
        this.recheckEnchantmentForStack = null;
        this.hasUnsentEquipmentChanges = true;
        for (int itr = 0, len = this.items.length; itr < len; ++itr) {
            this.items[itr] = ItemStack.EMPTY;
        }
        for (final Map.Entry<EquipmentSlot, ItemStack> entry : items.entrySet()) {
            this.items[entry.getKey().ordinal()] = entry.getValue();
        }
    }
    
    public EntityEquipment() {
        this.items = new ItemStack[EquipmentSlot.VALUES.length];
        this.shouldTickEnchantments = false;
        this.recheckEnchantmentForStack = null;
        this.hasUnsentEquipmentChanges = true;
        for (int itr = 0, len = this.items.length; itr < len; ++itr) {
            this.items[itr] = ItemStack.EMPTY;
        }
    }
    
    public ItemStack set(final EquipmentSlot slot, final ItemStack stack) {
        final int index = slot.ordinal();
        final ItemStack previous = this.items[index];
        this.onEquipmentReplaced(previous, stack);
        this.items[index] = stack;
        return previous;
    }
    
    public ItemStack get(final EquipmentSlot slot) {
        return this.items[slot.ordinal()];
    }
    
    public boolean isEmpty() {
        for (final ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
    
    public void tick(final Entity entity) {
        for (final EquipmentSlot slot : EquipmentSlot.VALUES) {
            final ItemStack itemStack = this.items[slot.ordinal()];
            if (!itemStack.isEmpty()) {
                itemStack.inventoryTick(entity.level(), entity, slot);
            }
        }
    }
    
    public void setAll(final EntityEquipment equipment) {
        this.onClear();
        for (int itr = 0, len = this.items.length; itr < len; ++itr) {
            final ItemStack newStack = equipment.items[itr];
            this.items[itr] = newStack;
            if (!newStack.isEmpty()) {
                if (!this.shouldTickEnchantments) {
                    this.shouldTickEnchantments = stackHasTickableEnchantment(newStack);
                }
                if (!newStack.isEmpty()) {
                    newStack.subscribe(this, 0);
                }
            }
        }
    }
    
    public void dropAll(final LivingEntity entity) {
        for (final ItemStack itemStack : this.items) {
            entity.drop(itemStack, true, false);
        }
        this.clear();
    }
    
    public void clear() {
        this.onClear();
        for (int itr = 0, len = this.items.length; itr < len; ++itr) {
            this.items[itr] = ItemStack.EMPTY;
        }
    }
    
    public boolean has(final EquipmentSlot slot) {
        return this.items[slot.ordinal()] != ItemStack.EMPTY;
    }
    
    static {
        CODEC = Codec.unboundedMap(EquipmentSlot.CODEC, ItemStack.CODEC).xmap(map -> {
            final EnumMap<EquipmentSlot, ItemStack> map2 = new EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);
            map2.putAll(map);
            return new EntityEquipment(map2);
        }, entityEquipment -> {
            final EnumMap<EquipmentSlot, ItemStack> map3 = new EnumMap<EquipmentSlot, ItemStack>(EquipmentSlot.class);
            for (int itr = 0, len = entityEquipment.items.length; itr < len; ++itr) {
                final ItemStack itemStack = entityEquipment.items[itr];
                if (!itemStack.isEmpty()) {
                    map3.put(EquipmentSlot.VALUES[itr], itemStack);
                }
            }
            return map3;
        });
    }
}
