// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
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
import net.minecraft.world.item.ItemStack;
import com.google.common.collect.Sets;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class EnchantedCountIncreaseFunction extends LootItemConditionalFunction
{
    public static final int NO_LIMIT = 0;
    public static final MapCodec<EnchantedCountIncreaseFunction> CODEC;
    private final Holder<Enchantment> enchantment;
    private final NumberProvider value;
    private final int limit;
    
    EnchantedCountIncreaseFunction(final List<LootItemCondition> predicates, final Holder<Enchantment> enchantment, final NumberProvider value, final int limit) {
        super(predicates);
        this.enchantment = enchantment;
        this.value = value;
        this.limit = limit;
    }
    
    @Override
    public LootItemFunctionType<EnchantedCountIncreaseFunction> getType() {
        return LootItemFunctions.ENCHANTED_COUNT_INCREASE;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return (Set<ContextKey<?>>)Sets.union((Set<?>)ImmutableSet.of(LootContextParams.ATTACKING_ENTITY), (Set<?>)this.value.getReferencedContextParams());
    }
    
    private boolean hasLimit() {
        return this.limit > 0;
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final Entity entity = context.getOptionalParameter(LootContextParams.ATTACKING_ENTITY);
        if (entity instanceof final LivingEntity livingEntity) {
            final int enchantmentLevel = EnchantmentHelper.getEnchantmentLevel(this.enchantment, livingEntity);
            if (enchantmentLevel == 0) {
                return stack;
            }
            final float f = enchantmentLevel * this.value.getFloat(context);
            stack.grow(Math.round(f));
            if (this.hasLimit()) {
                stack.limitSize(this.limit);
            }
        }
        return stack;
    }
    
    public static Builder lootingMultiplier(final HolderLookup.Provider registries, final NumberProvider count) {
        final HolderLookup.RegistryLookup<Enchantment> registryLookup = registries.lookupOrThrow((ResourceKey<? extends Registry<? extends Enchantment>>)Registries.ENCHANTMENT);
        return new Builder(registryLookup.getOrThrow(Enchantments.LOOTING), count);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P3<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Holder, NumberProvider, Integer>)instance.group(Enchantment.CODEC.fieldOf("enchantment").forGetter(enchantedCountIncreaseFunction -> enchantedCountIncreaseFunction.enchantment), NumberProviders.CODEC.fieldOf("count").forGetter(enchantedCountIncreaseFunction -> enchantedCountIncreaseFunction.value), Codec.INT.optionalFieldOf("limit", 0).forGetter(enchantedCountIncreaseFunction -> enchantedCountIncreaseFunction.limit))).apply(instance, EnchantedCountIncreaseFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final Holder<Enchantment> enchantment;
        private final NumberProvider count;
        private int limit;
        
        public Builder(final Holder<Enchantment> enchantment, final NumberProvider count) {
            this.limit = 0;
            this.enchantment = enchantment;
            this.count = count;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder setLimit(final int limit) {
            this.limit = limit;
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new EnchantedCountIncreaseFunction(this.getConditions(), this.enchantment, this.count, this.limit);
        }
    }
}
