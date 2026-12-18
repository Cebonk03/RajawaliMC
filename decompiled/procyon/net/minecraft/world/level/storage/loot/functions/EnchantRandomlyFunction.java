// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.logging.LogUtils;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import net.minecraft.core.RegistryCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.ItemLike;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.function.Function;
import net.minecraft.core.Holder;
import java.util.stream.Stream;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import com.mojang.serialization.MapCodec;
import org.slf4j.Logger;

public class EnchantRandomlyFunction extends LootItemConditionalFunction
{
    private static final Logger LOGGER;
    public static final MapCodec<EnchantRandomlyFunction> CODEC;
    private final Optional<HolderSet<Enchantment>> options;
    private final boolean onlyCompatible;
    
    EnchantRandomlyFunction(final List<LootItemCondition> predicates, final Optional<HolderSet<Enchantment>> options, final boolean onlyCompatible) {
        super(predicates);
        this.options = options;
        this.onlyCompatible = onlyCompatible;
    }
    
    @Override
    public LootItemFunctionType<EnchantRandomlyFunction> getType() {
        return LootItemFunctions.ENCHANT_RANDOMLY;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final RandomSource random = context.getRandom();
        final boolean isBook = stack.is(Items.BOOK);
        final boolean flag = !isBook && this.onlyCompatible;
        final Stream<Holder<Enchantment>> stream = this.options.map((Function<? super HolderSet<Enchantment>, ? extends Stream<Holder<Enchantment>>>)HolderSet::stream).orElseGet(() -> context.getLevel().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).listElements().map((Function<? super Holder.Reference<Object>, ?>)Function.identity())).filter(holder -> !flag || holder.value().canEnchant(stack));
        final List<Holder<Enchantment>> list = stream.toList();
        final Optional<Holder<Enchantment>> randomSafe = Util.getRandomSafe(list, random);
        if (randomSafe.isEmpty()) {
            EnchantRandomlyFunction.LOGGER.warn("Couldn't find a compatible enchantment for {}", stack);
            return stack;
        }
        return enchantItem(stack, randomSafe.get(), random);
    }
    
    private static ItemStack enchantItem(ItemStack stack, final Holder<Enchantment> enchantment, final RandomSource random) {
        final int randomInt = Mth.nextInt(random, enchantment.value().getMinLevel(), enchantment.value().getMaxLevel());
        if (stack.is(Items.BOOK)) {
            stack = new ItemStack(Items.ENCHANTED_BOOK);
        }
        stack.enchant(enchantment, randomInt);
        return stack;
    }
    
    public static Builder randomEnchantment() {
        return new Builder();
    }
    
    public static Builder randomApplicableEnchantment(final HolderLookup.Provider registries) {
        return randomEnchantment().withOneOf(registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ON_RANDOM_LOOT));
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Optional, Boolean>)instance.group(RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT).optionalFieldOf("options").forGetter(enchantRandomlyFunction -> enchantRandomlyFunction.options), Codec.BOOL.optionalFieldOf("only_compatible", true).forGetter(enchantRandomlyFunction -> enchantRandomlyFunction.onlyCompatible))).apply(instance, EnchantRandomlyFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private Optional<HolderSet<Enchantment>> options;
        private boolean onlyCompatible;
        
        public Builder() {
            this.options = Optional.empty();
            this.onlyCompatible = true;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder withEnchantment(final Holder<Enchantment> enchantment) {
            this.options = Optional.of((HolderSet<Enchantment>)HolderSet.direct(enchantment));
            return this;
        }
        
        public Builder withOneOf(final HolderSet<Enchantment> enchantments) {
            this.options = Optional.of(enchantments);
            return this;
        }
        
        public Builder allowingIncompatibleEnchantments() {
            this.onlyCompatible = false;
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new EnchantRandomlyFunction(this.getConditions(), this.options, this.onlyCompatible);
        }
    }
}
