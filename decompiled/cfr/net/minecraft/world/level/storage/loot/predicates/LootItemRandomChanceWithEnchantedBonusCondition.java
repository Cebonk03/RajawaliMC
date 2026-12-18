/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;

public record LootItemRandomChanceWithEnchantedBonusCondition(float unenchantedChance, LevelBasedValue enchantedChance, Holder<Enchantment> enchantment) implements LootItemCondition
{
    public static final MapCodec<LootItemRandomChanceWithEnchantedBonusCondition> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(((MapCodec)Codec.floatRange(0.0f, 1.0f).fieldOf("unenchanted_chance")).forGetter(LootItemRandomChanceWithEnchantedBonusCondition::unenchantedChance), ((MapCodec)LevelBasedValue.CODEC.fieldOf("enchanted_chance")).forGetter(LootItemRandomChanceWithEnchantedBonusCondition::enchantedChance), ((MapCodec)Enchantment.CODEC.fieldOf("enchantment")).forGetter(LootItemRandomChanceWithEnchantedBonusCondition::enchantment)).apply((Applicative<LootItemRandomChanceWithEnchantedBonusCondition, ?>)instance, LootItemRandomChanceWithEnchantedBonusCondition::new));
    private static transient /* synthetic */ String wOPvpJYPtd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.RANDOM_CHANCE_WITH_ENCHANTED_BONUS;
    }

    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.ATTACKING_ENTITY);
    }

    @Override
    public boolean test(LootContext context) {
        int n;
        Entity entity = context.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            n = EnchantmentHelper.getEnchantmentLevel(this.enchantment, livingEntity);
        } else {
            n = 0;
        }
        int i = n;
        float f = i > 0 ? this.enchantedChance.calculate(i) : this.unenchantedChance;
        return context.getRandom().nextFloat() < f;
    }

    public static LootItemCondition.Builder randomChanceAndLootingBoost(HolderLookup.Provider registries, float base, float perLevelAfterFirst) {
        HolderGetter registryLookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
        return () -> LootItemRandomChanceWithEnchantedBonusCondition.lambda$randomChanceAndLootingBoost$1(base, perLevelAfterFirst, (HolderLookup.RegistryLookup)registryLookup);
    }

    private static /* synthetic */ LootItemCondition lambda$randomChanceAndLootingBoost$1(float base, float perLevelAfterFirst, HolderLookup.RegistryLookup registryLookup) {
        return new LootItemRandomChanceWithEnchantedBonusCondition(base, new LevelBasedValue.Linear(base + perLevelAfterFirst, perLevelAfterFirst), registryLookup.getOrThrow(Enchantments.LOOTING));
    }
}

