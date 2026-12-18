// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.providers;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.ItemStack;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.HolderSet;

record EnchantmentsByCostWithDifficulty(HolderSet<Enchantment> enchantments, int minCost, int maxCostSpan) implements EnchantmentProvider {
    public static final int MAX_ALLOWED_VALUE_PART = 10000;
    public static final MapCodec<EnchantmentsByCostWithDifficulty> CODEC;
    
    @Override
    public void enchant(final ItemStack stack, final ItemEnchantments.Mutable enchantments, final RandomSource random, final DifficultyInstance difficulty) {
        final float specialMultiplier = difficulty.getSpecialMultiplier();
        final int i = Mth.randomBetweenInclusive(random, this.minCost, this.minCost + (int)(specialMultiplier * this.maxCostSpan));
        for (final EnchantmentInstance enchantmentInstance : EnchantmentHelper.selectEnchantment(random, stack, i, this.enchantments.stream())) {
            enchantments.upgrade(enchantmentInstance.enchantment(), enchantmentInstance.level());
        }
    }
    
    @Override
    public MapCodec<EnchantmentsByCostWithDifficulty> codec() {
        return EnchantmentsByCostWithDifficulty.CODEC;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT).fieldOf("enchantments").forGetter(EnchantmentsByCostWithDifficulty::enchantments), ExtraCodecs.intRange(1, 10000).fieldOf("min_cost").forGetter(EnchantmentsByCostWithDifficulty::minCost), ExtraCodecs.intRange(0, 10000).fieldOf("max_cost_span").forGetter(EnchantmentsByCostWithDifficulty::maxCostSpan)).apply(instance, EnchantmentsByCostWithDifficulty::new));
    }
}
