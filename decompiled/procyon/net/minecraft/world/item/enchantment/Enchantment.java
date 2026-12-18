// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment;

import com.mojang.datafixers.util.Function8;
import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.MapCodec;
import java.util.function.BiFunction;
import net.minecraft.util.Util;
import net.minecraft.resources.Identifier;
import java.util.ArrayList;
import net.minecraft.util.Unit;
import net.minecraft.world.item.enchantment.effects.EnchantmentAttributeEffect;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.HashMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.RegistryFixedCodec;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import org.apache.commons.lang3.mutable.MutableFloat;
import java.util.Iterator;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.enchantment.effects.DamageImmunity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.EnchantmentTags;
import com.google.common.collect.Maps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;
import java.util.Map;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;

record Enchantment(Component description, EnchantmentDefinition definition, HolderSet<Enchantment> exclusiveSet, DataComponentMap effects) {
    public static final int MAX_LEVEL = 255;
    public static final Codec<Enchantment> DIRECT_CODEC;
    public static final Codec<Holder<Enchantment>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<Enchantment>> STREAM_CODEC;
    
    public static Cost constantCost(final int cost) {
        return new Cost(cost, 0);
    }
    
    public static Cost dynamicCost(final int base, final int perLevel) {
        return new Cost(base, perLevel);
    }
    
    public static EnchantmentDefinition definition(final HolderSet<Item> supportedItems, final HolderSet<Item> primaryItems, final int weight, final int maxLevel, final Cost minCost, final Cost maxCost, final int anvilCost, final EquipmentSlotGroup... slots) {
        return new EnchantmentDefinition(supportedItems, Optional.of(primaryItems), weight, maxLevel, minCost, maxCost, anvilCost, List.of(slots));
    }
    
    public static EnchantmentDefinition definition(final HolderSet<Item> supportedItems, final int weight, final int maxLevel, final Cost minCost, final Cost maxCost, final int anvilCost, final EquipmentSlotGroup... slots) {
        return new EnchantmentDefinition(supportedItems, Optional.empty(), weight, maxLevel, minCost, maxCost, anvilCost, List.of(slots));
    }
    
    public Map<EquipmentSlot, ItemStack> getSlotItems(final LivingEntity entity) {
        final Map<EquipmentSlot, ItemStack> map = (Map<EquipmentSlot, ItemStack>)Maps.newEnumMap(EquipmentSlot.class);
        for (final EquipmentSlot equipmentSlot : EquipmentSlot.VALUES) {
            if (this.matchingSlot(equipmentSlot)) {
                final ItemStack itemBySlot = entity.getItemBySlot(equipmentSlot);
                if (!itemBySlot.isEmpty()) {
                    map.put(equipmentSlot, itemBySlot);
                }
            }
        }
        return map;
    }
    
    public HolderSet<Item> getSupportedItems() {
        return this.definition.supportedItems();
    }
    
    public boolean matchingSlot(final EquipmentSlot slot) {
        for (int itr = 0, len = this.definition.slots.size(); itr < len; ++itr) {
            if (this.definition.slots.get(itr).test(slot)) {
                return true;
            }
        }
        return false;
    }
    
    public boolean isPrimaryItem(final ItemStack stack) {
        return this.isSupportedItem(stack) && (this.definition.primaryItems.isEmpty() || stack.is(this.definition.primaryItems.get()));
    }
    
    public boolean isSupportedItem(final ItemStack item) {
        return item.is(this.definition.supportedItems);
    }
    
    public int getWeight() {
        return this.definition.weight();
    }
    
    public int getAnvilCost() {
        return this.definition.anvilCost();
    }
    
    public int getMinLevel() {
        return 1;
    }
    
    public int getMaxLevel() {
        return this.definition.maxLevel();
    }
    
    public int getMinCost(final int level) {
        return this.definition.minCost().calculate(level);
    }
    
    public int getMaxCost(final int level) {
        return this.definition.maxCost().calculate(level);
    }
    
    @Override
    public String toString() {
        return "Enchantment " + this.description.getString();
    }
    
    public static boolean areCompatible(final Holder<Enchantment> first, final Holder<Enchantment> second) {
        return !first.equals(second) && !first.value().exclusiveSet.contains(second) && !second.value().exclusiveSet.contains(first);
    }
    
    public static Component getFullname(final Holder<Enchantment> enchantment, final int level) {
        MutableComponent mutableComponent = enchantment.value().description.copy();
        if (enchantment.is(EnchantmentTags.CURSE)) {
            mutableComponent = ComponentUtils.mergeStyles(mutableComponent, Style.EMPTY.withColor(ChatFormatting.RED));
        }
        else {
            mutableComponent = ComponentUtils.mergeStyles(mutableComponent, Style.EMPTY.withColor(ChatFormatting.GRAY));
        }
        if (level != 1 || enchantment.value().getMaxLevel() != 1) {
            mutableComponent.append(CommonComponents.SPACE).append(Component.translatable("enchantment.level." + level));
        }
        return mutableComponent;
    }
    
    public boolean canEnchant(final ItemStack stack) {
        return this.definition.supportedItems().contains(stack.getItemHolder());
    }
    
    public <T> List<T> getEffects(final DataComponentType<List<T>> component) {
        return this.effects.getOrDefault(component, List.of());
    }
    
    public boolean isImmuneToDamage(final ServerLevel level, final int enchantmentLevel, final Entity entity, final DamageSource damageSource) {
        final LootContext lootContext = damageContext(level, enchantmentLevel, entity, damageSource);
        for (final ConditionalEffect<DamageImmunity> conditionalEffect : this.getEffects(EnchantmentEffectComponents.DAMAGE_IMMUNITY)) {
            if (conditionalEffect.matches(lootContext)) {
                return true;
            }
        }
        return false;
    }
    
    public void modifyDamageProtection(final ServerLevel level, final int enchantmentLevel, final ItemStack stack, final Entity entity, final DamageSource damageSource, final MutableFloat damageProtection) {
        final LootContext lootContext = damageContext(level, enchantmentLevel, entity, damageSource);
        for (final ConditionalEffect<EnchantmentValueEffect> conditionalEffect : this.getEffects(EnchantmentEffectComponents.DAMAGE_PROTECTION)) {
            if (conditionalEffect.matches(lootContext)) {
                damageProtection.setValue(conditionalEffect.effect().process(enchantmentLevel, entity.getRandom(), damageProtection.floatValue()));
            }
        }
    }
    
    public void modifyDurabilityChange(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final MutableFloat durabilityChange) {
        this.modifyItemFilteredCount(EnchantmentEffectComponents.ITEM_DAMAGE, level, enchantmentLevel, tool, durabilityChange);
    }
    
    public void modifyAmmoCount(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final MutableFloat ammoCount) {
        this.modifyItemFilteredCount(EnchantmentEffectComponents.AMMO_USE, level, enchantmentLevel, tool, ammoCount);
    }
    
    public void modifyPiercingCount(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final MutableFloat piercingCount) {
        this.modifyItemFilteredCount(EnchantmentEffectComponents.PROJECTILE_PIERCING, level, enchantmentLevel, tool, piercingCount);
    }
    
    public void modifyBlockExperience(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final MutableFloat blockExperience) {
        this.modifyItemFilteredCount(EnchantmentEffectComponents.BLOCK_EXPERIENCE, level, enchantmentLevel, tool, blockExperience);
    }
    
    public void modifyMobExperience(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final MutableFloat mobExperience) {
        this.modifyEntityFilteredValue(EnchantmentEffectComponents.MOB_EXPERIENCE, level, enchantmentLevel, tool, entity, mobExperience);
    }
    
    public void modifyDurabilityToRepairFromXp(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final MutableFloat durabilityToRepairFromXp) {
        this.modifyItemFilteredCount(EnchantmentEffectComponents.REPAIR_WITH_XP, level, enchantmentLevel, tool, durabilityToRepairFromXp);
    }
    
    public void modifyTridentReturnToOwnerAcceleration(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final MutableFloat tridentReturnToOwnerAcceleration) {
        this.modifyEntityFilteredValue(EnchantmentEffectComponents.TRIDENT_RETURN_ACCELERATION, level, enchantmentLevel, tool, entity, tridentReturnToOwnerAcceleration);
    }
    
    public void modifyTridentSpinAttackStrength(final RandomSource random, final int enchantmentLevel, final MutableFloat value) {
        this.modifyUnfilteredValue(EnchantmentEffectComponents.TRIDENT_SPIN_ATTACK_STRENGTH, random, enchantmentLevel, value);
    }
    
    public void modifyFishingTimeReduction(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final MutableFloat fishingTimeReduction) {
        this.modifyEntityFilteredValue(EnchantmentEffectComponents.FISHING_TIME_REDUCTION, level, enchantmentLevel, tool, entity, fishingTimeReduction);
    }
    
    public void modifyFishingLuckBonus(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final MutableFloat fishingLuckBonus) {
        this.modifyEntityFilteredValue(EnchantmentEffectComponents.FISHING_LUCK_BONUS, level, enchantmentLevel, tool, entity, fishingLuckBonus);
    }
    
    public void modifyDamage(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final DamageSource damageSource, final MutableFloat damage) {
        this.modifyDamageFilteredValue(EnchantmentEffectComponents.DAMAGE, level, enchantmentLevel, tool, entity, damageSource, damage);
    }
    
    public void modifyFallBasedDamage(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final DamageSource damageSource, final MutableFloat fallBasedDamage) {
        this.modifyDamageFilteredValue(EnchantmentEffectComponents.SMASH_DAMAGE_PER_FALLEN_BLOCK, level, enchantmentLevel, tool, entity, damageSource, fallBasedDamage);
    }
    
    public void modifyKnockback(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final DamageSource damageSource, final MutableFloat knockback) {
        this.modifyDamageFilteredValue(EnchantmentEffectComponents.KNOCKBACK, level, enchantmentLevel, tool, entity, damageSource, knockback);
    }
    
    public void modifyArmorEffectivness(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final DamageSource damageSource, final MutableFloat armorEffectiveness) {
        this.modifyDamageFilteredValue(EnchantmentEffectComponents.ARMOR_EFFECTIVENESS, level, enchantmentLevel, tool, entity, damageSource, armorEffectiveness);
    }
    
    public void doPostAttack(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final EnchantmentTarget target, final Entity entity, final DamageSource damageSource) {
        for (final TargetedConditionalEffect<EnchantmentEntityEffect> targetedConditionalEffect : this.getEffects(EnchantmentEffectComponents.POST_ATTACK)) {
            if (target == targetedConditionalEffect.enchanted()) {
                doPostAttack(targetedConditionalEffect, level, enchantmentLevel, item, entity, damageSource);
            }
        }
    }
    
    public static void doPostAttack(final TargetedConditionalEffect<EnchantmentEntityEffect> effect, final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final DamageSource damageSource) {
        if (effect.matches(damageContext(level, enchantmentLevel, entity, damageSource))) {
            final Entity entity2 = switch (effect.affected()) {
                default -> throw new MatchException(null, null);
                case ATTACKER -> damageSource.getEntity();
                case DAMAGING_ENTITY -> damageSource.getDirectEntity();
                case VICTIM -> entity;
            };
            if (entity2 != null) {
                effect.effect().apply(level, enchantmentLevel, item, entity2, entity2.position());
            }
        }
    }
    
    public void doLunge(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity) {
        applyEffects((List<ConditionalEffect<Object>>)this.getEffects((DataComponentType<List<ConditionalEffect<T>>>)EnchantmentEffectComponents.POST_PIERCING_ATTACK), entityContext(level, enchantmentLevel, entity, entity.position()), enchantmentEntityEffect -> enchantmentEntityEffect.apply(level, enchantmentLevel, item, entity, entity.position()));
    }
    
    public void modifyProjectileCount(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final MutableFloat projectileCount) {
        this.modifyEntityFilteredValue(EnchantmentEffectComponents.PROJECTILE_COUNT, level, enchantmentLevel, tool, entity, projectileCount);
    }
    
    public void modifyProjectileSpread(final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final MutableFloat projectileSpread) {
        this.modifyEntityFilteredValue(EnchantmentEffectComponents.PROJECTILE_SPREAD, level, enchantmentLevel, tool, entity, projectileSpread);
    }
    
    public void modifyCrossbowChargeTime(final RandomSource random, final int enchantmentLevel, final MutableFloat value) {
        this.modifyUnfilteredValue(EnchantmentEffectComponents.CROSSBOW_CHARGE_TIME, random, enchantmentLevel, value);
    }
    
    public void modifyUnfilteredValue(final DataComponentType<EnchantmentValueEffect> component, final RandomSource random, final int enchantmentLevel, final MutableFloat value) {
        final EnchantmentValueEffect enchantmentValueEffect = this.effects.get((DataComponentType<? extends EnchantmentValueEffect>)component);
        if (enchantmentValueEffect != null) {
            value.setValue(enchantmentValueEffect.process(enchantmentLevel, random, value.floatValue()));
        }
    }
    
    public void tick(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity) {
        applyEffects((List<ConditionalEffect<Object>>)this.getEffects((DataComponentType<List<ConditionalEffect<T>>>)EnchantmentEffectComponents.TICK), entityContext(level, enchantmentLevel, entity, entity.position()), enchantmentEntityEffect -> enchantmentEntityEffect.apply(level, enchantmentLevel, item, entity, entity.position()));
    }
    
    public void onProjectileSpawned(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity) {
        applyEffects((List<ConditionalEffect<Object>>)this.getEffects((DataComponentType<List<ConditionalEffect<T>>>)EnchantmentEffectComponents.PROJECTILE_SPAWNED), entityContext(level, enchantmentLevel, entity, entity.position()), enchantmentEntityEffect -> enchantmentEntityEffect.apply(level, enchantmentLevel, item, entity, entity.position()));
    }
    
    public void onHitBlock(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 pos, final BlockState state) {
        applyEffects((List<ConditionalEffect<Object>>)this.getEffects((DataComponentType<List<ConditionalEffect<T>>>)EnchantmentEffectComponents.HIT_BLOCK), blockHitContext(level, enchantmentLevel, entity, pos, state), enchantmentEntityEffect -> enchantmentEntityEffect.apply(level, enchantmentLevel, item, entity, pos));
    }
    
    private void modifyItemFilteredCount(final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component, final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final MutableFloat value) {
        applyEffects((List<ConditionalEffect<Object>>)this.getEffects((DataComponentType<List<ConditionalEffect<T>>>)component), itemContext(level, enchantmentLevel, tool), enchantmentValueEffect -> value.setValue(enchantmentValueEffect.process(enchantmentLevel, level.getRandom(), value.floatValue())));
    }
    
    private void modifyEntityFilteredValue(final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component, final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final MutableFloat value) {
        applyEffects((List<ConditionalEffect<Object>>)this.getEffects((DataComponentType<List<ConditionalEffect<T>>>)component), entityContext(level, enchantmentLevel, entity, entity.position()), enchantmentValueEffect -> value.setValue(enchantmentValueEffect.process(enchantmentLevel, entity.getRandom(), value.floatValue())));
    }
    
    private void modifyDamageFilteredValue(final DataComponentType<List<ConditionalEffect<EnchantmentValueEffect>>> component, final ServerLevel level, final int enchantmentLevel, final ItemStack tool, final Entity entity, final DamageSource damageSource, final MutableFloat value) {
        applyEffects((List<ConditionalEffect<Object>>)this.getEffects((DataComponentType<List<ConditionalEffect<T>>>)component), damageContext(level, enchantmentLevel, entity, damageSource), enchantmentValueEffect -> value.setValue(enchantmentValueEffect.process(enchantmentLevel, entity.getRandom(), value.floatValue())));
    }
    
    public static LootContext damageContext(final ServerLevel level, final int enchantmentLevel, final Entity entity, final DamageSource damageSource) {
        final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel).withParameter(LootContextParams.ORIGIN, entity.position()).withParameter(LootContextParams.DAMAGE_SOURCE, damageSource).withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity()).withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity()).create(LootContextParamSets.ENCHANTED_DAMAGE);
        return new LootContext.Builder(lootParams).create(Optional.empty());
    }
    
    private static LootContext itemContext(final ServerLevel level, final int enchantmentLevel, final ItemStack tool) {
        final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.TOOL, tool).withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel).create(LootContextParamSets.ENCHANTED_ITEM);
        return new LootContext.Builder(lootParams).create(Optional.empty());
    }
    
    private static LootContext locationContext(final ServerLevel level, final int enchantmentLevel, final Entity entity, final boolean enchantmentActive) {
        final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel).withParameter(LootContextParams.ORIGIN, entity.position()).withParameter(LootContextParams.ENCHANTMENT_ACTIVE, enchantmentActive).create(LootContextParamSets.ENCHANTED_LOCATION);
        return new LootContext.Builder(lootParams).create(Optional.empty());
    }
    
    private static LootContext entityContext(final ServerLevel level, final int enchantmentLevel, final Entity entity, final Vec3 origin) {
        final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel).withParameter(LootContextParams.ORIGIN, origin).create(LootContextParamSets.ENCHANTED_ENTITY);
        return new LootContext.Builder(lootParams).create(Optional.empty());
    }
    
    private static LootContext blockHitContext(final ServerLevel level, final int enchantmentLevel, final Entity entity, final Vec3 origin, final BlockState state) {
        final LootParams lootParams = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ENCHANTMENT_LEVEL, enchantmentLevel).withParameter(LootContextParams.ORIGIN, origin).withParameter(LootContextParams.BLOCK_STATE, state).create(LootContextParamSets.HIT_BLOCK);
        return new LootContext.Builder(lootParams).create(Optional.empty());
    }
    
    private static <T> void applyEffects(final List<ConditionalEffect<T>> effects, final LootContext context, final Consumer<T> applier) {
        for (final ConditionalEffect<T> conditionalEffect : effects) {
            if (conditionalEffect.matches(context)) {
                applier.accept(conditionalEffect.effect());
            }
        }
    }
    
    public void runLocationChangedEffects(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final LivingEntity entity) {
        final EquipmentSlot equipmentSlot = item.inSlot();
        if (equipmentSlot != null) {
            final Map<Enchantment, Set<EnchantmentLocationBasedEffect>> map = entity.activeLocationDependentEnchantments(equipmentSlot);
            if (!this.matchingSlot(equipmentSlot)) {
                final Set<EnchantmentLocationBasedEffect> set = map.remove(this);
                if (set != null) {
                    set.forEach(effect -> effect.onDeactivated(item, entity, entity.position(), enchantmentLevel));
                }
            }
            else {
                Set<EnchantmentLocationBasedEffect> set = map.get(this);
                for (final ConditionalEffect<EnchantmentLocationBasedEffect> conditionalEffect : this.getEffects(EnchantmentEffectComponents.LOCATION_CHANGED)) {
                    final EnchantmentLocationBasedEffect enchantmentLocationBasedEffect = conditionalEffect.effect();
                    final boolean flag = set != null && set.contains(enchantmentLocationBasedEffect);
                    if (conditionalEffect.matches(locationContext(level, enchantmentLevel, entity, flag))) {
                        if (!flag) {
                            if (set == null) {
                                set = new ObjectArraySet<EnchantmentLocationBasedEffect>();
                                map.put(this, set);
                            }
                            set.add(enchantmentLocationBasedEffect);
                        }
                        enchantmentLocationBasedEffect.onChangedBlock(level, enchantmentLevel, item, entity, entity.position(), !flag);
                    }
                    else {
                        if (set == null || !set.remove(enchantmentLocationBasedEffect)) {
                            continue;
                        }
                        enchantmentLocationBasedEffect.onDeactivated(item, entity, entity.position(), enchantmentLevel);
                    }
                }
                if (set != null && set.isEmpty()) {
                    map.remove(this);
                }
            }
        }
    }
    
    public void stopLocationBasedEffects(final int enchantmentLevel, final EnchantedItemInUse item, final LivingEntity entity) {
        final EquipmentSlot equipmentSlot = item.inSlot();
        if (equipmentSlot != null) {
            final Set<EnchantmentLocationBasedEffect> set = entity.activeLocationDependentEnchantments(equipmentSlot).remove(this);
            if (set != null) {
                for (final EnchantmentLocationBasedEffect enchantmentLocationBasedEffect : set) {
                    enchantmentLocationBasedEffect.onDeactivated(item, entity, entity.position(), enchantmentLevel);
                }
            }
        }
    }
    
    public static Builder enchantment(final EnchantmentDefinition definition) {
        return new Builder(definition);
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ComponentSerialization.CODEC.fieldOf("description").forGetter(Enchantment::description), EnchantmentDefinition.CODEC.forGetter(Enchantment::definition), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT).optionalFieldOf("exclusive_set", HolderSet.direct((Holder<Object>[])new Holder[0])).forGetter(Enchantment::exclusiveSet), EnchantmentEffectComponents.CODEC.optionalFieldOf("effects", DataComponentMap.EMPTY).forGetter(Enchantment::effects)).apply(instance, Enchantment::new));
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT);
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<Enchantment>>)Registries.ENCHANTMENT);
    }
    
    public static class Builder
    {
        private final EnchantmentDefinition definition;
        private HolderSet<Enchantment> exclusiveSet;
        private final Map<DataComponentType<?>, List<?>> effectLists;
        private final DataComponentMap.Builder effectMapBuilder;
        
        public Builder(final EnchantmentDefinition definition) {
            this.exclusiveSet = (HolderSet<Enchantment>)HolderSet.direct((Holder<Object>[])new Holder[0]);
            this.effectLists = new HashMap<DataComponentType<?>, List<?>>();
            this.effectMapBuilder = DataComponentMap.builder();
            this.definition = definition;
        }
        
        public Builder exclusiveWith(final HolderSet<Enchantment> exclusiveSet) {
            this.exclusiveSet = exclusiveSet;
            return this;
        }
        
        public <E> Builder withEffect(final DataComponentType<List<ConditionalEffect<E>>> component, final E effect, final LootItemCondition.Builder requirements) {
            this.getEffectsList(component).add(new ConditionalEffect<E>(effect, Optional.of(requirements.build())));
            return this;
        }
        
        public <E> Builder withEffect(final DataComponentType<List<ConditionalEffect<E>>> component, final E effect) {
            this.getEffectsList(component).add(new ConditionalEffect<E>(effect, Optional.empty()));
            return this;
        }
        
        public <E> Builder withEffect(final DataComponentType<List<TargetedConditionalEffect<E>>> component, final EnchantmentTarget enchanted, final EnchantmentTarget affected, final E effect, final LootItemCondition.Builder requirements) {
            this.getEffectsList(component).add(new TargetedConditionalEffect<E>(enchanted, affected, effect, Optional.of(requirements.build())));
            return this;
        }
        
        public <E> Builder withEffect(final DataComponentType<List<TargetedConditionalEffect<E>>> component, final EnchantmentTarget enchanted, final EnchantmentTarget affected, final E effect) {
            this.getEffectsList(component).add(new TargetedConditionalEffect<E>(enchanted, affected, effect, Optional.empty()));
            return this;
        }
        
        public Builder withEffect(final DataComponentType<List<EnchantmentAttributeEffect>> component, final EnchantmentAttributeEffect effect) {
            this.getEffectsList(component).add(effect);
            return this;
        }
        
        public <E> Builder withSpecialEffect(final DataComponentType<E> component, final E value) {
            this.effectMapBuilder.set(component, value);
            return this;
        }
        
        public Builder withEffect(final DataComponentType<Unit> component) {
            this.effectMapBuilder.set(component, Unit.INSTANCE);
            return this;
        }
        
        private <E> List<E> getEffectsList(final DataComponentType<List<E>> component) {
            return (List)this.effectLists.computeIfAbsent(component, dataComponentType -> {
                final ArrayList<Object> list = new ArrayList<Object>();
                this.effectMapBuilder.set(component, list);
                return list;
            });
        }
        
        public Enchantment build(final Identifier location) {
            return new Enchantment(Component.translatable(Util.makeDescriptionId("enchantment", location)), this.definition, this.exclusiveSet, this.effectMapBuilder.build());
        }
    }
    
    record Cost(int base, int perLevelAboveFirst) {
        public static final Codec<Cost> CODEC;
        
        public int calculate(final int level) {
            return this.base + this.perLevelAboveFirst * (level - 1);
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("base").forGetter(Cost::base), Codec.INT.fieldOf("per_level_above_first").forGetter(Cost::perLevelAboveFirst)).apply(instance, Cost::new));
        }
    }
    
    record EnchantmentDefinition(HolderSet<Item> supportedItems, Optional<HolderSet<Item>> primaryItems, int weight, int maxLevel, Cost minCost, Cost maxCost, int anvilCost, List<EquipmentSlotGroup> slots) {
        public static final MapCodec<EnchantmentDefinition> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ITEM).fieldOf("supported_items").forGetter(EnchantmentDefinition::supportedItems), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ITEM).optionalFieldOf("primary_items").forGetter(EnchantmentDefinition::primaryItems), ExtraCodecs.intRange(1, 1024).fieldOf("weight").forGetter(EnchantmentDefinition::weight), ExtraCodecs.intRange(1, 255).fieldOf("max_level").forGetter(EnchantmentDefinition::maxLevel), Cost.CODEC.fieldOf("min_cost").forGetter(EnchantmentDefinition::minCost), Cost.CODEC.fieldOf("max_cost").forGetter(EnchantmentDefinition::maxCost), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("anvil_cost").forGetter(EnchantmentDefinition::anvilCost), EquipmentSlotGroup.CODEC.listOf().fieldOf("slots").forGetter(EnchantmentDefinition::slots)).apply(instance, EnchantmentDefinition::new));
        }
    }
}
