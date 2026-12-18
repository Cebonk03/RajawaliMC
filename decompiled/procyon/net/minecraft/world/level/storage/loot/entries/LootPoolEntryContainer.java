// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.storage.loot.entries;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.storage.loot.predicates.ConditionUserBuilder;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.ValidationContext;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.loot.LootContext;
import java.util.function.Predicate;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import java.util.List;

public abstract class LootPoolEntryContainer implements ComposableEntryContainer
{
    protected final List<LootItemCondition> conditions;
    private final Predicate<LootContext> compositeCondition;
    
    protected LootPoolEntryContainer(final List<LootItemCondition> conditions) {
        this.conditions = conditions;
        this.compositeCondition = Util.allOf((List<? extends Predicate<? super LootContext>>)conditions);
    }
    
    protected static <T extends LootPoolEntryContainer> Products.P1<RecordCodecBuilder.Mu<T>, List<LootItemCondition>> commonFields(final RecordCodecBuilder.Instance<T> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<T>, List<LootItemCondition>>)LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(container -> container.conditions));
    }
    
    public void validate(final ValidationContext validationContext) {
        for (int i = 0; i < this.conditions.size(); ++i) {
            this.conditions.get(i).validate(validationContext.forChild(new ProblemReporter.IndexedFieldPathElement("conditions", i)));
        }
    }
    
    protected final boolean canRun(final LootContext lootContext) {
        return this.compositeCondition.test(lootContext);
    }
    
    public abstract LootPoolEntryType getType();
    
    public abstract static class Builder<T extends Builder<T>> implements ConditionUserBuilder<T>
    {
        private final ImmutableList.Builder<LootItemCondition> conditions;
        
        public Builder() {
            this.conditions = ImmutableList.builder();
        }
        
        protected abstract T getThis();
        
        @Override
        public T when(final LootItemCondition.Builder conditionBuilder) {
            this.conditions.add(conditionBuilder.build());
            return this.getThis();
        }
        
        @Override
        public final T unwrap() {
            return this.getThis();
        }
        
        protected List<LootItemCondition> getConditions() {
            return this.conditions.build();
        }
        
        public AlternativesEntry.Builder otherwise(final Builder<?> childBuilder) {
            return new AlternativesEntry.Builder((Builder<?>[])new Builder[] { this, childBuilder });
        }
        
        public EntryGroup.Builder append(final Builder<?> childBuilder) {
            return new EntryGroup.Builder((Builder<?>[])new Builder[] { this, childBuilder });
        }
        
        public SequentialEntry.Builder then(final Builder<?> childBuilder) {
            return new SequentialEntry.Builder((Builder<?>[])new Builder[] { this, childBuilder });
        }
        
        public abstract LootPoolEntryContainer build();
    }
}
