// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import java.util.function.Function;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Predicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;

public abstract class LootItemConditionalFunction implements LootItemFunction
{
    protected final List<LootItemCondition> predicates;
    private final Predicate<LootContext> compositePredicates;
    
    protected LootItemConditionalFunction(final List<LootItemCondition> predicates) {
        this.predicates = predicates;
        this.compositePredicates = Util.allOf((List<? extends Predicate<? super LootContext>>)predicates);
    }
    
    @Override
    public abstract LootItemFunctionType<? extends LootItemConditionalFunction> getType();
    
    protected static <T extends LootItemConditionalFunction> Products.P1<RecordCodecBuilder.Mu<T>, List<LootItemCondition>> commonFields(final RecordCodecBuilder.Instance<T> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<T>, List<LootItemCondition>>)LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(lootItemConditionalFunction -> lootItemConditionalFunction.predicates));
    }
    
    @Override
    public final ItemStack apply(final ItemStack stack, final LootContext context) {
        return this.compositePredicates.test(context) ? this.run(stack, context) : stack;
    }
    
    protected abstract ItemStack run(final ItemStack p0, final LootContext p1);
    
    @Override
    public void validate(final ValidationContext context) {
        super.validate(context);
        for (int i = 0; i < this.predicates.size(); ++i) {
            this.predicates.get(i).validate(context.forChild(new ProblemReporter.IndexedFieldPathElement("conditions", i)));
        }
    }
    
    protected static Builder<?> simpleBuilder(final Function<List<LootItemCondition>, LootItemFunction> constructor) {
        return new DummyBuilder(constructor);
    }
    
    public abstract static class Builder<T extends Builder<T>> implements LootItemFunction.Builder, ConditionUserBuilder<T>
    {
        private final ImmutableList.Builder<LootItemCondition> conditions;
        
        public Builder() {
            this.conditions = ImmutableList.builder();
        }
        
        @Override
        public T when(final LootItemCondition.Builder conditionBuilder) {
            this.conditions.add(conditionBuilder.build());
            return this.getThis();
        }
        
        @Override
        public final T unwrap() {
            return this.getThis();
        }
        
        protected abstract T getThis();
        
        protected List<LootItemCondition> getConditions() {
            return this.conditions.build();
        }
    }
    
    static final class DummyBuilder extends Builder<DummyBuilder>
    {
        private final Function<List<LootItemCondition>, LootItemFunction> constructor;
        
        public DummyBuilder(final Function<List<LootItemCondition>, LootItemFunction> constructor) {
            this.constructor = constructor;
        }
        
        @Override
        protected DummyBuilder getThis() {
            return this;
        }
        
        @Override
        public LootItemFunction build() {
            return this.constructor.apply(this.getConditions());
        }
    }
}
