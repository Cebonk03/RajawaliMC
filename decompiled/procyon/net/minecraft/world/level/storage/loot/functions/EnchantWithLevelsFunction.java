// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.HolderSet;
import java.util.Optional;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import com.mojang.serialization.MapCodec;

public class EnchantWithLevelsFunction extends LootItemConditionalFunction
{
    public static final MapCodec<EnchantWithLevelsFunction> CODEC;
    private final NumberProvider levels;
    private final Optional<HolderSet<Enchantment>> options;
    
    EnchantWithLevelsFunction(final List<LootItemCondition> predicates, final NumberProvider levels, final Optional<HolderSet<Enchantment>> options) {
        super(predicates);
        this.levels = levels;
        this.options = options;
    }
    
    @Override
    public LootItemFunctionType<EnchantWithLevelsFunction> getType() {
        return LootItemFunctions.ENCHANT_WITH_LEVELS;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.levels.getReferencedContextParams();
    }
    
    public ItemStack run(final ItemStack stack, final LootContext context) {
        final RandomSource random = context.getRandom();
        final RegistryAccess registryAccess = context.getLevel().registryAccess();
        return EnchantmentHelper.enchantItem(random, stack, this.levels.getInt(context), registryAccess, this.options);
    }
    
    public static Builder enchantWithLevels(final HolderLookup.Provider registries, final NumberProvider levels) {
        return new Builder(levels).fromOptions(registries.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).getOrThrow(EnchantmentTags.ON_RANDOM_LOOT));
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, NumberProvider, Optional>)instance.group(NumberProviders.CODEC.fieldOf("levels").forGetter(function -> function.levels), RegistryCodecs.homogeneousList((ResourceKey<? extends Registry<Object>>)Registries.ENCHANTMENT).optionalFieldOf("options").forGetter(function -> function.options))).apply(instance, EnchantWithLevelsFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final NumberProvider levels;
        private Optional<HolderSet<Enchantment>> options;
        
        public Builder(final NumberProvider levels) {
            this.options = Optional.empty();
            this.levels = levels;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder fromOptions(final HolderSet<Enchantment> options) {
            this.options = Optional.of(options);
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new EnchantWithLevelsFunction(this.getConditions(), this.levels, this.options);
        }
    }
}
