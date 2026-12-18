// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.LevelBasedValue;

record LootItemRandomChanceWithEnchantedBonusCondition(float unenchantedChance, LevelBasedValue enchantedChance, Holder<Enchantment> enchantment) implements LootItemCondition {
    public static final MapCodec<LootItemRandomChanceWithEnchantedBonusCondition> CODEC;
    
    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.RANDOM_CHANCE_WITH_ENCHANTED_BONUS;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Set.of(LootContextParams.ATTACKING_ENTITY);
    }
    
    @Override
    public boolean test(final LootContext context) {
        final Entity entity = context.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);
        int enchantmentLevel;
        if (entity instanceof final LivingEntity livingEntity) {
            enchantmentLevel = EnchantmentHelper.getEnchantmentLevel(this.enchantment, livingEntity);
        }
        else {
            enchantmentLevel = 0;
        }
        final int i = enchantmentLevel;
        final float f = (i > 0) ? this.enchantedChance.calculate(i) : this.unenchantedChance;
        return context.getRandom().nextFloat() < f;
    }
    
    public static Builder randomChanceAndLootingBoost(final HolderLookup.Provider registries, final float base, final float perLevelAfterFirst) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return () -> {
            new LootItemRandomChanceWithEnchantedBonusCondition(base, new LevelBasedValue.Linear(base + perLevelAfterFirst, perLevelAfterFirst), registryLookup.getOrThrow(Enchantments.LOOTING));
            return;
        };
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.floatRange(0.0f, 1.0f).fieldOf("unenchanted_chance").forGetter(LootItemRandomChanceWithEnchantedBonusCondition::unenchantedChance), LevelBasedValue.CODEC.fieldOf("enchanted_chance").forGetter(LootItemRandomChanceWithEnchantedBonusCondition::enchantedChance), Enchantment.CODEC.fieldOf("enchantment").forGetter(LootItemRandomChanceWithEnchantedBonusCondition::enchantment)).apply(instance, LootItemRandomChanceWithEnchantedBonusCondition::new));
    }
}
