// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableSet;
import net.minecraft.util.context.ContextKey;
import java.util.Set;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.Holder;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class SetEnchantmentsFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SetEnchantmentsFunction> CODEC;
    private final Map<Holder<Enchantment>, NumberProvider> enchantments;
    private final boolean add;
    
    SetEnchantmentsFunction(final List<LootItemCondition> predicates, final Map<Holder<Enchantment>, NumberProvider> enchantments, final boolean add) {
        super(predicates);
        this.enchantments = Map.copyOf((Map<? extends Holder<Enchantment>, ? extends NumberProvider>)enchantments);
        this.add = add;
    }
    
    @Override
    public LootItemFunctionType<SetEnchantmentsFunction> getType() {
        return LootItemFunctions.SET_ENCHANTMENTS;
    }
    
    @Override
    public Set<ContextKey<?>> getReferencedContextParams() {
        return this.enchantments.values().stream().flatMap(numberProvider -> numberProvider.getReferencedContextParams().stream()).collect((Collector<? super Object, ?, Set<ContextKey<?>>>)ImmutableSet.toImmutableSet());
    }
    
    public ItemStack run(ItemStack stack, final LootContext context) {
        if (stack.is(Items.BOOK)) {
            stack = stack.transmuteCopy(Items.ENCHANTED_BOOK);
        }
        EnchantmentHelper.updateEnchantments(stack, mutable -> {
            if (this.add) {
                this.enchantments.forEach((holder, numberProvider) -> mutable.set(holder, Mth.clamp(mutable.getLevel(holder) + numberProvider.getInt(context), 0, 255)));
            }
            else {
                this.enchantments.forEach((holder, numberProvider) -> mutable.set(holder, Mth.clamp(numberProvider.getInt(context), 0, 255)));
            }
            return;
        });
        return stack;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> LootItemConditionalFunction.commonFields((RecordCodecBuilder.Instance<LootItemConditionalFunction>)instance).and((Products.P2<RecordCodecBuilder.Mu<LootItemConditionalFunction>, Map, Boolean>)instance.group(Codec.unboundedMap(Enchantment.CODEC, NumberProviders.CODEC).optionalFieldOf("enchantments", Map.of()).forGetter(setEnchantmentsFunction -> setEnchantmentsFunction.enchantments), Codec.BOOL.fieldOf("add").orElse(false).forGetter(setEnchantmentsFunction -> setEnchantmentsFunction.add))).apply(instance, SetEnchantmentsFunction::new));
    }
    
    public static class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final ImmutableMap.Builder<Holder<Enchantment>, NumberProvider> enchantments;
        private final boolean add;
        
        public Builder() {
            this(false);
        }
        
        public Builder(final boolean add) {
            this.enchantments = ImmutableMap.builder();
            this.add = add;
        }
        
        @Override
        protected Builder getThis() {
            return this;
        }
        
        public Builder withEnchantment(final Holder<Enchantment> enchantment, final NumberProvider level) {
            this.enchantments.put(enchantment, level);
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return new SetEnchantmentsFunction(this.getConditions(), this.enchantments.build(), this.add);
        }
    }
}
