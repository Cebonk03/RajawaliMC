// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import java.util.Collection;
import java.util.Objects;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.util.Mth;
import com.google.common.collect.Lists;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.Util;
import java.util.ArrayList;
import java.util.function.Predicate;
import org.apache.commons.lang3.mutable.MutableObject;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import org.apache.commons.lang3.mutable.MutableBoolean;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import org.apache.commons.lang3.mutable.MutableFloat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;

public class EnchantmentHelper
{
    public static int getItemEnchantmentLevel(final Holder<Enchantment> enchantment, final ItemStack stack) {
        final ItemEnchantments itemEnchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        return itemEnchantments.getLevel(enchantment);
    }
    
    public static ItemEnchantments updateEnchantments(final ItemStack stack, final Consumer<ItemEnchantments.Mutable> updater) {
        return updateEnchantments(stack, updater, false);
    }
    
    public static ItemEnchantments updateEnchantments(final ItemStack stack, final Consumer<ItemEnchantments.Mutable> updater, final boolean createComponentIfMissing) {
        final DataComponentType<ItemEnchantments> componentType = getComponentType(stack);
        final ItemEnchantments itemEnchantments = createComponentIfMissing ? stack.getOrDefault(componentType, ItemEnchantments.EMPTY) : stack.get((DataComponentType<? extends ItemEnchantments>)componentType);
        if (itemEnchantments == null) {
            return ItemEnchantments.EMPTY;
        }
        final ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(itemEnchantments);
        updater.accept(mutable);
        final ItemEnchantments itemEnchantments2 = mutable.toImmutable();
        stack.set(componentType, itemEnchantments2);
        return itemEnchantments2;
    }
    
    public static boolean canStoreEnchantments(final ItemStack stack) {
        return stack.has(getComponentType(stack));
    }
    
    public static void setEnchantments(final ItemStack stack, final ItemEnchantments enchantments) {
        stack.set(getComponentType(stack), enchantments);
    }
    
    public static ItemEnchantments getEnchantmentsForCrafting(final ItemStack stack) {
        return stack.getOrDefault(getComponentType(stack), ItemEnchantments.EMPTY);
    }
    
    private static DataComponentType<ItemEnchantments> getComponentType(final ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
    }
    
    public static boolean hasAnyEnchantments(final ItemStack stack) {
        return !stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty() || !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
    }
    
    public static int processDurabilityChange(final ServerLevel level, final ItemStack stack, final int damage) {
        final MutableFloat mutableFloat = new MutableFloat((float)damage);
        runIterationOnItem(stack, (enchantment, enchantmentLevel) -> enchantment.value().modifyDurabilityChange(level, enchantmentLevel, stack, mutableFloat));
        return mutableFloat.intValue();
    }
    
    public static int processAmmoUse(final ServerLevel level, final ItemStack weapon, final ItemStack ammo, final int count) {
        final MutableFloat mutableFloat = new MutableFloat((float)count);
        runIterationOnItem(weapon, (enchantment, level1) -> enchantment.value().modifyAmmoCount(level, level1, ammo, mutableFloat));
        return mutableFloat.intValue();
    }
    
    public static int processBlockExperience(final ServerLevel level, final ItemStack stack, final int experience) {
        final MutableFloat mutableFloat = new MutableFloat((float)experience);
        runIterationOnItem(stack, (enchantment, level1) -> enchantment.value().modifyBlockExperience(level, level1, stack, mutableFloat));
        return mutableFloat.intValue();
    }
    
    public static int processMobExperience(final ServerLevel level, final Entity killer, final Entity mob, final int experience) {
        if (killer instanceof final LivingEntity livingEntity) {
            final MutableFloat mutableFloat = new MutableFloat((float)experience);
            runIterationOnEquipment(livingEntity, (enchantment, level1, item) -> enchantment.value().modifyMobExperience(level, level1, item.itemStack(), mob, mutableFloat));
            return mutableFloat.intValue();
        }
        return experience;
    }
    
    public static ItemStack createBook(final EnchantmentInstance enchantment) {
        final ItemStack itemStack = new ItemStack(Items.ENCHANTED_BOOK);
        itemStack.enchant(enchantment.enchantment(), enchantment.level());
        return itemStack;
    }
    
    private static void runIterationOnItem(final ItemStack stack, final EnchantmentVisitor visitor) {
        final ItemEnchantments itemEnchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (final Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
            visitor.accept(entry.getKey(), entry.getIntValue());
        }
    }
    
    private static void runIterationOnItem(final ItemStack stack, final EquipmentSlot slot, final LivingEntity entity, final EnchantmentInSlotVisitor visitor) {
        if (!stack.isEmpty()) {
            final ItemEnchantments itemEnchantments = stack.get((DataComponentType<? extends ItemEnchantments>)DataComponents.ENCHANTMENTS);
            if (itemEnchantments != null && !itemEnchantments.isEmpty()) {
                final EnchantedItemInUse enchantedItemInUse = new EnchantedItemInUse(stack, slot, entity);
                for (final Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
                    final Holder<Enchantment> holder = entry.getKey();
                    if (holder.value().matchingSlot(slot)) {
                        visitor.accept(holder, entry.getIntValue(), enchantedItemInUse);
                    }
                }
            }
        }
    }
    
    private static void runIterationOnEquipment(final LivingEntity entity, final EnchantmentInSlotVisitor visitor) {
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            runIterationOnItem(entity.getItemBySlot(equipmentSlot), equipmentSlot, entity, visitor);
        }
    }
    
    public static boolean isImmuneToDamage(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource) {
        final MutableBoolean mutableBoolean = new MutableBoolean();
        runIterationOnEquipment(entity, (enchantment, level1, item) -> mutableBoolean.setValue(mutableBoolean.isTrue() || enchantment.value().isImmuneToDamage(level, level1, entity, damageSource)));
        return mutableBoolean.isTrue();
    }
    
    public static float getDamageProtection(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource) {
        final MutableFloat mutableFloat = new MutableFloat(0.0f);
        runIterationOnEquipment(entity, (enchantment, level1, item) -> enchantment.value().modifyDamageProtection(level, level1, item.itemStack(), entity, damageSource, mutableFloat));
        return mutableFloat.floatValue();
    }
    
    public static float modifyDamage(final ServerLevel level, final ItemStack tool, final Entity entity, final DamageSource damageSource, final float damage) {
        final MutableFloat mutableFloat = new MutableFloat(damage);
        runIterationOnItem(tool, (enchantment, level1) -> enchantment.value().modifyDamage(level, level1, tool, entity, damageSource, mutableFloat));
        return mutableFloat.floatValue();
    }
    
    public static float modifyFallBasedDamage(final ServerLevel level, final ItemStack tool, final Entity entity, final DamageSource damageSource, final float fallBasedDamage) {
        final MutableFloat mutableFloat = new MutableFloat(fallBasedDamage);
        runIterationOnItem(tool, (enchantment, level1) -> enchantment.value().modifyFallBasedDamage(level, level1, tool, entity, damageSource, mutableFloat));
        return mutableFloat.floatValue();
    }
    
    public static float modifyArmorEffectiveness(final ServerLevel level, final ItemStack tool, final Entity entity, final DamageSource damageSource, final float armorEffectiveness) {
        final MutableFloat mutableFloat = new MutableFloat(armorEffectiveness);
        runIterationOnItem(tool, (enchantment, level1) -> enchantment.value().modifyArmorEffectivness(level, level1, tool, entity, damageSource, mutableFloat));
        return mutableFloat.floatValue();
    }
    
    public static float modifyKnockback(final ServerLevel level, final ItemStack tool, final Entity entity, final DamageSource damageSource, final float knockback) {
        final MutableFloat mutableFloat = new MutableFloat(knockback);
        runIterationOnItem(tool, (enchantment, level1) -> enchantment.value().modifyKnockback(level, level1, tool, entity, damageSource, mutableFloat));
        return mutableFloat.floatValue();
    }
    
    public static void doPostAttackEffects(final ServerLevel level, final Entity entity, final DamageSource damageSource) {
        final Entity entity2 = damageSource.getEntity();
        if (entity2 instanceof final LivingEntity livingEntity) {
            doPostAttackEffectsWithItemSource(level, entity, damageSource, livingEntity.getWeaponItem());
        }
        else {
            doPostAttackEffectsWithItemSource(level, entity, damageSource, null);
        }
    }
    
    public static void doLungeEffects(final ServerLevel level, final Entity entity) {
        if (entity instanceof final LivingEntity livingEntity) {
            runIterationOnItem(entity.getWeaponItem(), EquipmentSlot.MAINHAND, livingEntity, (enchantment, level1, item) -> enchantment.value().doLunge(level, level1, item, entity));
        }
    }
    
    public static void doPostAttackEffectsWithItemSource(final ServerLevel level, final Entity entity, final DamageSource damageSource, final ItemStack itemSource) {
        doPostAttackEffectsWithItemSourceOnBreak(level, entity, damageSource, itemSource, null);
    }
    
    public static void doPostAttackEffectsWithItemSourceOnBreak(final ServerLevel level, final Entity entity, final DamageSource damageSource, final ItemStack itemSource, final Consumer<Item> onBreak) {
        if (entity instanceof final LivingEntity livingEntity) {
            runIterationOnEquipment(livingEntity, (enchantment, level1, item) -> enchantment.value().doPostAttack(level, level1, item, EnchantmentTarget.VICTIM, entity, damageSource));
        }
        if (itemSource != null) {
            final Entity entity2 = damageSource.getEntity();
            if (entity2 instanceof final LivingEntity livingEntity) {
                runIterationOnItem(itemSource, EquipmentSlot.MAINHAND, livingEntity, (enchantment, level1, item) -> enchantment.value().doPostAttack(level, level1, item, EnchantmentTarget.ATTACKER, entity, damageSource));
            }
            else if (onBreak != null) {
                final EnchantedItemInUse enchantedItemInUse = new EnchantedItemInUse(itemSource, null, null, onBreak);
                runIterationOnItem(itemSource, (enchantment, level1) -> enchantment.value().doPostAttack(level, level1, enchantedItemInUse, EnchantmentTarget.ATTACKER, entity, damageSource));
            }
        }
    }
    
    public static void runLocationChangedEffects(final ServerLevel level, final LivingEntity entity) {
        runIterationOnEquipment(entity, (enchantment, level1, item) -> enchantment.value().runLocationChangedEffects(level, level1, item, entity));
    }
    
    public static void runLocationChangedEffects(final ServerLevel level, final ItemStack stack, final LivingEntity entity, final EquipmentSlot slot) {
        runIterationOnItem(stack, slot, entity, (enchantment, level1, item) -> enchantment.value().runLocationChangedEffects(level, level1, item, entity));
    }
    
    public static void stopLocationBasedEffects(final LivingEntity entity) {
        runIterationOnEquipment(entity, (enchantment, level, item) -> enchantment.value().stopLocationBasedEffects(level, item, entity));
    }
    
    public static void stopLocationBasedEffects(final ItemStack stack, final LivingEntity entity, final EquipmentSlot slot) {
        runIterationOnItem(stack, slot, entity, (enchantment, level, item) -> enchantment.value().stopLocationBasedEffects(level, item, entity));
    }
    
    public static void tickEffects(final ServerLevel level, final LivingEntity entity) {
        runIterationOnEquipment(entity, (enchantment, level1, item) -> enchantment.value().tick(level, level1, item, entity));
    }
    
    public static int getEnchantmentLevel(final Holder<Enchantment> enchantment, final LivingEntity entity) {
        final Iterable<ItemStack> iterable = enchantment.value().getSlotItems(entity).values();
        int i = 0;
        for (final ItemStack itemStack : iterable) {
            final int itemEnchantmentLevel = getItemEnchantmentLevel(enchantment, itemStack);
            if (itemEnchantmentLevel > i) {
                i = itemEnchantmentLevel;
            }
        }
        return i;
    }
    
    public static int processProjectileCount(final ServerLevel level, final ItemStack tool, final Entity entity, final int projectileCount) {
        final MutableFloat mutableFloat = new MutableFloat((float)projectileCount);
        runIterationOnItem(tool, (enchantment, level1) -> enchantment.value().modifyProjectileCount(level, level1, tool, entity, mutableFloat));
        return Math.max(0, mutableFloat.intValue());
    }
    
    public static float processProjectileSpread(final ServerLevel level, final ItemStack tool, final Entity entity, final float projectileSpread) {
        final MutableFloat mutableFloat = new MutableFloat(projectileSpread);
        runIterationOnItem(tool, (enchantment, level1) -> enchantment.value().modifyProjectileSpread(level, level1, tool, entity, mutableFloat));
        return Math.max(0.0f, mutableFloat.floatValue());
    }
    
    public static int getPiercingCount(final ServerLevel level, final ItemStack firedFromWeapon, final ItemStack pickupItemStack) {
        final MutableFloat mutableFloat = new MutableFloat(0.0f);
        runIterationOnItem(firedFromWeapon, (enchantment, level1) -> enchantment.value().modifyPiercingCount(level, level1, pickupItemStack, mutableFloat));
        return Math.max(0, mutableFloat.intValue());
    }
    
    public static void onProjectileSpawned(final ServerLevel level, final ItemStack firedFromWeapon, final Projectile projectile, final Consumer<Item> onBreak) {
        final Entity owner = projectile.getOwner();
        LivingEntity livingEntity3;
        if (owner instanceof final LivingEntity livingEntity4) {
            final LivingEntity livingEntity = livingEntity3 = livingEntity4;
        }
        else {
            livingEntity3 = null;
        }
        final LivingEntity livingEntity2 = livingEntity3;
        final EnchantedItemInUse enchantedItemInUse = new EnchantedItemInUse(firedFromWeapon, null, livingEntity2, onBreak);
        runIterationOnItem(firedFromWeapon, (enchantment, level1) -> enchantment.value().onProjectileSpawned(level, level1, enchantedItemInUse, projectile));
    }
    
    public static void onHitBlock(final ServerLevel level, final ItemStack stack, final LivingEntity owner, final Entity entity, final EquipmentSlot slot, final Vec3 pos, final BlockState state, final Consumer<Item> onBreak) {
        final EnchantedItemInUse enchantedItemInUse = new EnchantedItemInUse(stack, slot, owner, onBreak);
        runIterationOnItem(stack, (enchantment, level1) -> enchantment.value().onHitBlock(level, level1, enchantedItemInUse, entity, pos, state));
    }
    
    public static int modifyDurabilityToRepairFromXp(final ServerLevel level, final ItemStack stack, final int durabilityToRepairFromXp) {
        final MutableFloat mutableFloat = new MutableFloat((float)durabilityToRepairFromXp);
        runIterationOnItem(stack, (enchantment, level1) -> enchantment.value().modifyDurabilityToRepairFromXp(level, level1, stack, mutableFloat));
        return Math.max(0, mutableFloat.intValue());
    }
    
    public static float processEquipmentDropChance(final ServerLevel level, final LivingEntity entity, final DamageSource damageSource, final float equipmentDropChance) {
        final MutableFloat mutableFloat = new MutableFloat(equipmentDropChance);
        final RandomSource random = entity.getRandom();
        runIterationOnEquipment(entity, (enchantment, level1, item) -> {
            final LootContext lootContext = Enchantment.damageContext(level, level1, entity, damageSource);
            enchantment.value().getEffects(EnchantmentEffectComponents.EQUIPMENT_DROPS).forEach(targetedConditionalEffect -> {
                if (targetedConditionalEffect.enchanted() == EnchantmentTarget.VICTIM && targetedConditionalEffect.affected() == EnchantmentTarget.VICTIM && targetedConditionalEffect.matches(lootContext)) {
                    mutableFloat.setValue(targetedConditionalEffect.effect().process(level1, random, mutableFloat.floatValue()));
                }
            });
            return;
        });
        final Entity entity2 = damageSource.getEntity();
        if (entity2 instanceof final LivingEntity livingEntity) {
            runIterationOnEquipment(livingEntity, (enchantment, level1, item) -> {
                final LootContext lootContext2 = Enchantment.damageContext(level, level1, entity, damageSource);
                enchantment.value().getEffects(EnchantmentEffectComponents.EQUIPMENT_DROPS).forEach(targetedConditionalEffect -> {
                    if (targetedConditionalEffect.enchanted() == EnchantmentTarget.ATTACKER && targetedConditionalEffect.affected() == EnchantmentTarget.VICTIM && targetedConditionalEffect.matches(lootContext)) {
                        mutableFloat.setValue(targetedConditionalEffect.effect().process(level1, random, mutableFloat.floatValue()));
                    }
                });
                return;
            });
        }
        return mutableFloat.floatValue();
    }
    
    public static void forEachModifier(final ItemStack stack, final EquipmentSlotGroup slotGroup, final BiConsumer<Holder<Attribute>, AttributeModifier> action) {
        runIterationOnItem(stack, (enchantment, level) -> enchantment.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES).forEach(enchantmentAttributeEffect -> {
            if (enchantment.value().definition().slots().contains(slotGroup)) {
                action.accept(enchantmentAttributeEffect.attribute(), enchantmentAttributeEffect.getModifier(level, slotGroup));
            }
        }));
    }
    
    public static void forEachModifier(final ItemStack stack, final EquipmentSlot slot, final BiConsumer<Holder<Attribute>, AttributeModifier> action) {
        runIterationOnItem(stack, (enchantment, level) -> enchantment.value().getEffects(EnchantmentEffectComponents.ATTRIBUTES).forEach(enchantmentAttributeEffect -> {
            if (enchantment.value().matchingSlot(slot)) {
                action.accept(enchantmentAttributeEffect.attribute(), enchantmentAttributeEffect.getModifier(level, slot));
            }
        }));
    }
    
    public static int getFishingLuckBonus(final ServerLevel level, final ItemStack stack, final Entity entity) {
        final MutableFloat mutableFloat = new MutableFloat(0.0f);
        runIterationOnItem(stack, (enchantment, level1) -> enchantment.value().modifyFishingLuckBonus(level, level1, stack, entity, mutableFloat));
        return Math.max(0, mutableFloat.intValue());
    }
    
    public static float getFishingTimeReduction(final ServerLevel level, final ItemStack stack, final Entity entity) {
        final MutableFloat mutableFloat = new MutableFloat(0.0f);
        runIterationOnItem(stack, (enchantment, level1) -> enchantment.value().modifyFishingTimeReduction(level, level1, stack, entity, mutableFloat));
        return Math.max(0.0f, mutableFloat.floatValue());
    }
    
    public static int getTridentReturnToOwnerAcceleration(final ServerLevel level, final ItemStack stack, final Entity entity) {
        final MutableFloat mutableFloat = new MutableFloat(0.0f);
        runIterationOnItem(stack, (enchantment, level1) -> enchantment.value().modifyTridentReturnToOwnerAcceleration(level, level1, stack, entity, mutableFloat));
        return Math.max(0, mutableFloat.intValue());
    }
    
    public static float modifyCrossbowChargingTime(final ItemStack stack, final LivingEntity entity, final float crossbowChargingTime) {
        final MutableFloat mutableFloat = new MutableFloat(crossbowChargingTime);
        runIterationOnItem(stack, (enchantment, level) -> enchantment.value().modifyCrossbowChargeTime(entity.getRandom(), level, mutableFloat));
        return Math.max(0.0f, mutableFloat.floatValue());
    }
    
    public static float getTridentSpinAttackStrength(final ItemStack stack, final LivingEntity entity) {
        final MutableFloat mutableFloat = new MutableFloat(0.0f);
        runIterationOnItem(stack, (enchantment, level) -> enchantment.value().modifyTridentSpinAttackStrength(entity.getRandom(), level, mutableFloat));
        return mutableFloat.floatValue();
    }
    
    public static boolean hasTag(final ItemStack stack, final TagKey<Enchantment> tag) {
        final ItemEnchantments itemEnchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (final Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
            final Holder<Enchantment> holder = entry.getKey();
            if (holder.is(tag)) {
                return true;
            }
        }
        return false;
    }
    
    public static boolean has(final ItemStack stack, final DataComponentType<?> component) {
        final ItemEnchantments itemEnchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        for (final Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
            final Holder<Enchantment> enchantment = entry.getKey();
            if (enchantment.value().effects().has(component)) {
                return true;
            }
        }
        return false;
    }
    
    public static <T> Optional<T> pickHighestLevel(final ItemStack stack, final DataComponentType<List<T>> component) {
        final Pair<List<T>, Integer> highestLevel = getHighestLevel(stack, component);
        if (highestLevel != null) {
            final List<T> list = highestLevel.getFirst();
            final int second = highestLevel.getSecond();
            return Optional.of(list.get(Math.min(second, list.size()) - 1));
        }
        return Optional.empty();
    }
    
    public static <T> Pair<T, Integer> getHighestLevel(final ItemStack stack, final DataComponentType<T> component) {
        final MutableObject<Pair<T, Integer>> mutableObject = new MutableObject<Pair<T, Integer>>();
        runIterationOnItem(stack, (enchantment, level) -> {
            if (mutableObject.get() == null || ((Pair)mutableObject.get()).getSecond() < level) {
                final Object object = enchantment.value().effects().get((DataComponentType<?>)component);
                if (object != null) {
                    mutableObject.setValue(Pair.of(object, level));
                }
            }
            return;
        });
        return mutableObject.get();
    }
    
    public static Optional<EnchantedItemInUse> getRandomItemWith(final DataComponentType<?> component, final LivingEntity entity, final Predicate<ItemStack> filter) {
        final List<EnchantedItemInUse> list = new ArrayList<EnchantedItemInUse>();
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            final ItemStack itemBySlot = entity.getItemBySlot(equipmentSlot);
            if (filter.test(itemBySlot)) {
                final ItemEnchantments itemEnchantments = itemBySlot.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
                for (final Object2IntMap.Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
                    final Holder<Enchantment> holder = entry.getKey();
                    if (holder.value().effects().has(component) && holder.value().matchingSlot(equipmentSlot)) {
                        list.add(new EnchantedItemInUse(itemBySlot, equipmentSlot, entity));
                    }
                }
            }
        }
        return Util.getRandomSafe(list, entity.getRandom());
    }
    
    public static int getEnchantmentCost(final RandomSource random, final int enchantNum, int power, final ItemStack stack) {
        final Enchantable enchantable = stack.get((DataComponentType<? extends Enchantable>)DataComponents.ENCHANTABLE);
        if (enchantable == null) {
            return 0;
        }
        if (power > 15) {
            power = 15;
        }
        final int i = random.nextInt(8) + 1 + (power >> 1) + random.nextInt(power + 1);
        if (enchantNum == 0) {
            return Math.max(i / 3, 1);
        }
        return (enchantNum == 1) ? (i * 2 / 3 + 1) : Math.max(i, power * 2);
    }
    
    public static ItemStack enchantItem(final RandomSource random, final ItemStack stack, final int level, final RegistryAccess registryAccess, final Optional<? extends HolderSet<Enchantment>> possibleEnchantments) {
        return enchantItem(random, stack, level, possibleEnchantments.map((Function<? super HolderSet<Enchantment>, ? extends Stream<Holder<Enchantment>>>)HolderSet::stream).orElseGet(() -> registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).listElements().map(reference -> reference)));
    }
    
    public static ItemStack enchantItem(final RandomSource random, ItemStack stack, final int level, final Stream<Holder<Enchantment>> possibleEnchantments) {
        final List<EnchantmentInstance> list = selectEnchantment(random, stack, level, possibleEnchantments);
        if (stack.is(Items.BOOK)) {
            stack = new ItemStack(Items.ENCHANTED_BOOK);
        }
        for (final EnchantmentInstance enchantmentInstance : list) {
            stack.enchant(enchantmentInstance.enchantment(), enchantmentInstance.level());
        }
        return stack;
    }
    
    public static List<EnchantmentInstance> selectEnchantment(final RandomSource random, final ItemStack stack, int level, final Stream<Holder<Enchantment>> possibleEnchantments) {
        final List<EnchantmentInstance> list = (List<EnchantmentInstance>)Lists.newArrayList();
        final Enchantable enchantable = stack.get((DataComponentType<? extends Enchantable>)DataComponents.ENCHANTABLE);
        if (enchantable == null) {
            return list;
        }
        level += 1 + random.nextInt(enchantable.value() / 4 + 1) + random.nextInt(enchantable.value() / 4 + 1);
        final float f = (random.nextFloat() + random.nextFloat() - 1.0f) * 0.15f;
        level = Mth.clamp(Math.round(level + level * f), 1, Integer.MAX_VALUE);
        final List<EnchantmentInstance> availableEnchantmentResults = getAvailableEnchantmentResults(level, stack, possibleEnchantments);
        if (!availableEnchantmentResults.isEmpty()) {
            final Optional<EnchantmentInstance> randomItem = WeightedRandom.getRandomItem(random, availableEnchantmentResults, EnchantmentInstance::weight);
            final List<EnchantmentInstance> obj = list;
            Objects.requireNonNull(obj);
            randomItem.ifPresent(obj::add);
            while (random.nextInt(50) <= level) {
                if (!list.isEmpty()) {
                    filterCompatibleEnchantments(availableEnchantmentResults, list.getLast());
                }
                if (availableEnchantmentResults.isEmpty()) {
                    break;
                }
                final Optional<EnchantmentInstance> randomItem2 = WeightedRandom.getRandomItem(random, availableEnchantmentResults, EnchantmentInstance::weight);
                final List<EnchantmentInstance> obj2 = list;
                Objects.requireNonNull(obj2);
                randomItem2.ifPresent(obj2::add);
                level /= 2;
            }
        }
        return list;
    }
    
    public static void filterCompatibleEnchantments(final List<EnchantmentInstance> dataList, final EnchantmentInstance data) {
        dataList.removeIf(enchantmentInstance -> !Enchantment.areCompatible(data.enchantment(), enchantmentInstance.enchantment()));
    }
    
    public static boolean isEnchantmentCompatible(final Collection<Holder<Enchantment>> currentEnchantments, final Holder<Enchantment> newEnchantment) {
        for (final Holder<Enchantment> holder : currentEnchantments) {
            if (!Enchantment.areCompatible(holder, newEnchantment)) {
                return false;
            }
        }
        return true;
    }
    
    public static List<EnchantmentInstance> getAvailableEnchantmentResults(final int level, final ItemStack stack, final Stream<Holder<Enchantment>> possibleEnchantments) {
        final List<EnchantmentInstance> list = (List<EnchantmentInstance>)Lists.newArrayList();
        final boolean isBook = stack.is(Items.BOOK);
        possibleEnchantments.filter(holder -> holder.value().isPrimaryItem(stack) || isBook).forEach(holder -> {
            final Enchantment enchantment = holder.value();
            int level2 = enchantment.getMaxLevel();
            while (level2 >= enchantment.getMinLevel()) {
                if (level >= enchantment.getMinCost(level2) && level <= enchantment.getMaxCost(level2)) {
                    list.add(new EnchantmentInstance(holder, level2));
                    break;
                }
                else {
                    --level2;
                }
            }
            return;
        });
        return list;
    }
    
    public static void enchantItemFromProvider(final ItemStack stack, final RegistryAccess registries, final ResourceKey<EnchantmentProvider> key, final DifficultyInstance difficulty, final RandomSource random) {
        final EnchantmentProvider enchantmentProvider = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends EnchantmentProvider>>)Registries.ENCHANTMENT_PROVIDER).getValue(key);
        if (enchantmentProvider != null) {
            updateEnchantments(stack, mutable -> enchantmentProvider.enchant(stack, mutable, random, difficulty));
        }
    }
    
    @FunctionalInterface
    interface EnchantmentVisitor
    {
        void accept(final Holder<Enchantment> p0, final int p1);
    }
    
    @FunctionalInterface
    interface EnchantmentInSlotVisitor
    {
        void accept(final Holder<Enchantment> p0, final int p1, final EnchantedItemInUse p2);
    }
}
